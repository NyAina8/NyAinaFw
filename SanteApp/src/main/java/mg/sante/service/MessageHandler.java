package mg.sante.service;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.connection.CachingConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.stereotype.Component;

@Component
public class MessageHandler implements DisposableBean {
    private final CachingConnectionFactory connection;
    private final RabbitTemplate template;
    private final RabbitAdmin admin;
    private final String queue;

    public MessageHandler() {
        Properties properties = new Properties();
        try (InputStream input = getClass().getClassLoader().getResourceAsStream("application.properties")) {
            if (input != null) properties.load(input);
        } catch (IOException e) {
            throw new IllegalStateException("Configuration RabbitMQ illisible", e);
        }
        connection = new CachingConnectionFactory(
                setting(properties, "rabbitmq.host", "RABBITMQ_HOST"),
                Integer.parseInt(setting(properties, "rabbitmq.port", "RABBITMQ_PORT")));
        connection.setUsername(setting(properties, "rabbitmq.username", "RABBITMQ_USER"));
        connection.setPassword(setting(properties, "rabbitmq.password", "RABBITMQ_PASSWORD"));
        template = new RabbitTemplate(connection);
        admin = new RabbitAdmin(connection);
        queue = setting(properties, "rabbitmq.queue", "RABBITMQ_QUEUE");
    }

    private static String setting(Properties properties, String key, String environment) {
        String override = System.getenv(environment);
        return override != null && !override.isBlank() ? override : properties.getProperty(key);
    }

    public void send(String queue, Object message) {
        if (queue == null || queue.isBlank()) throw new IllegalArgumentException("File vide");
        admin.declareQueue(new Queue(queue, true));
        template.convertAndSend(queue, message);
    }

    public void sendPatient(long id) {
        if (id <= 0) throw new IllegalArgumentException("ID patient invalide");
        send(queue, Long.toString(id));
    }

    @Override
    public void destroy() {
        connection.destroy();
    }
}
