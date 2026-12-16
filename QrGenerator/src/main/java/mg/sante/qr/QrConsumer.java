package mg.sante.qr;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.concurrent.CountDownLatch;
import com.rabbitmq.client.DeliverCallback;
import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.ConnectionFactory;
import com.rabbitmq.client.GetResponse;

public final class QrConsumer {
    private static final String QUEUE = System.getenv().getOrDefault("RABBITMQ_QUEUE", "patients");

    public static void main(String[] args) throws Exception {
        Settings settings = Settings.parse(args);
        ConnectionFactory factory = new ConnectionFactory();
        String uri = System.getenv("RABBITMQ_URI");
        if (uri != null && !uri.isBlank()) {
            factory.setUri(uri);
        } else {
            factory.setHost(System.getenv().getOrDefault("RABBITMQ_HOST", "localhost"));
            factory.setPort(Integer.parseInt(System.getenv().getOrDefault("RABBITMQ_PORT", "5672")));
            factory.setUsername(System.getenv().getOrDefault("RABBITMQ_USER", "guest"));
            factory.setPassword(System.getenv().getOrDefault("RABBITMQ_PASSWORD", "guest"));
        }
        factory.setConnectionTimeout(3000);
        try (Connection connection = factory.newConnection(); Channel channel = connection.createChannel()) {
            channel.queueDeclare(QUEUE, true, false, false, null);
            QrConsumer consumer = new QrConsumer();
            if (settings.once()) {
                consumer.consumeOne(channel, settings);
            } else {
                CountDownLatch stopped = new CountDownLatch(1);
                Runtime.getRuntime().addShutdownHook(new Thread(stopped::countDown));
                channel.basicQos(1);
                DeliverCallback callback = (tag, delivery) -> {
                    try {
                        consumer.process(channel, settings, delivery.getEnvelope().getDeliveryTag(), delivery.getBody());
                    } catch (IOException | RuntimeException e) {
                        System.err.println("Generation QR echouee: " + e.getMessage());
                        channel.basicNack(delivery.getEnvelope().getDeliveryTag(), false, true);
                        channel.basicCancel(tag);
                        stopped.countDown();
                    }
                };
                channel.basicConsume(QUEUE, false, callback, tag -> stopped.countDown());
                stopped.await();
            }
        }
    }

    boolean consumeOne(Channel channel, Settings settings) throws IOException {
        GetResponse delivery = channel.basicGet(QUEUE, false);
        if (delivery == null) return false;
        process(channel, settings, delivery.getEnvelope().getDeliveryTag(), delivery.getBody());
        return true;
    }

    void process(Channel channel, Settings settings, long tag, byte[] body) throws IOException {
        try {
            long id = Long.parseLong(new String(body, StandardCharsets.UTF_8).trim());
            if (id <= 0) throw new NumberFormatException("ID non positif");
            System.out.println("Patient recu: " + id);
            QrImages.generate(settings.output(), settings.phpBaseUrl(), id);
            channel.basicAck(tag, false);
            System.out.println("QR genere pour le patient " + id);
        } catch (NumberFormatException e) {
            channel.basicAck(tag, false);
            System.err.println("Message patient invalide, ignore: " + new String(body, StandardCharsets.UTF_8));
        }
    }

    public record Settings(Path output, String phpBaseUrl, boolean once) {
        static Settings parse(String[] args) {
            String directory = System.getenv().getOrDefault("SANTE_QR_DIR",
                    System.getProperty("java.io.tmpdir") + "/nyainafw-sante-qr");
            String base = System.getenv().getOrDefault("SANTE_PHP_BASE_URL", "http://localhost:77");
            boolean once = false;
            for (int i = 0; i < args.length; i++) {
                switch (args[i]) {
                    case "--output" -> directory = args[++i];
                    case "--php-base" -> base = args[++i];
                    case "--once" -> once = true;
                    default -> throw new IllegalArgumentException("Option inconnue: " + args[i]);
                }
            }
            if (directory.isBlank() || !(base.startsWith("http://") || base.startsWith("https://"))) {
                throw new IllegalArgumentException("--output et --php-base invalides");
            }
            return new Settings(Path.of(directory), base, once);
        }
    }
}
