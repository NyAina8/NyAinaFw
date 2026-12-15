package mg.sante.qr;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;
import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.ConnectionFactory;
import com.rabbitmq.client.GetResponse;

public final class QrConsumer {
    private static final String QUEUE = "sante.patient.qr";

    public static void main(String[] args) throws Exception {
        Settings settings = Settings.parse(args);
        ConnectionFactory factory = new ConnectionFactory();
        factory.setUri(System.getenv().getOrDefault("RABBITMQ_URI", "amqp://guest:guest@localhost:5672"));
        factory.setConnectionTimeout(3000);
        try (Connection connection = factory.newConnection(); Channel channel = connection.createChannel()) {
            channel.queueDeclare(QUEUE, true, false, false, null);
            QrConsumer consumer = new QrConsumer();
            do {
                boolean processed = consumer.consumeOne(channel, settings);
                if (settings.once()) break;
                if (!processed) Thread.sleep(1000);
            } while (!Thread.currentThread().isInterrupted());
        }
    }

    boolean consumeOne(Channel channel, Settings settings) throws IOException {
        GetResponse delivery = channel.basicGet(QUEUE, false);
        if (delivery == null) return false;
        long tag = delivery.getEnvelope().getDeliveryTag();
        try {
            long id = Long.parseLong(new String(delivery.getBody(), StandardCharsets.UTF_8));
            if (id <= 0) throw new NumberFormatException("ID non positif");
            new QrGenerator().generate(settings.output(), settings.phpBaseUrl(), List.of(id));
            channel.basicAck(tag, false);
            System.out.println("QR genere pour le patient " + id);
            return true;
        } catch (NumberFormatException e) {
            channel.basicReject(tag, false);
            throw new IOException("Message patient invalide", e);
        } catch (IOException | RuntimeException e) {
            channel.basicNack(tag, false, true);
            throw e;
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
