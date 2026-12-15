package mg.sante.service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeoutException;
import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.ConnectionFactory;
import com.rabbitmq.client.MessageProperties;

public class PatientQrPublisher {
    public static final String QUEUE = "sante.patient.qr";

    public void publish(long patientId) {
        if (patientId <= 0) throw new IllegalArgumentException("ID patient invalide");
        ConnectionFactory factory = new ConnectionFactory();
        try {
            factory.setUri(System.getenv().getOrDefault("RABBITMQ_URI", "amqp://guest:guest@localhost:5672"));
            factory.setConnectionTimeout(3000);
            try (Connection connection = factory.newConnection(); Channel channel = connection.createChannel()) {
                channel.queueDeclare(QUEUE, true, false, false, null);
                channel.confirmSelect();
                channel.basicPublish("", QUEUE, MessageProperties.PERSISTENT_TEXT_PLAIN,
                        Long.toString(patientId).getBytes(StandardCharsets.UTF_8));
                channel.waitForConfirmsOrDie(5000);
            }
        } catch (IOException | TimeoutException | InterruptedException e) {
            if (e instanceof InterruptedException) Thread.currentThread().interrupt();
            throw new IllegalStateException("Publication RabbitMQ impossible", e);
        } catch (java.net.URISyntaxException | java.security.NoSuchAlgorithmException
                | java.security.KeyManagementException e) {
            throw new IllegalStateException("RABBITMQ_URI invalide", e);
        }
    }
}
