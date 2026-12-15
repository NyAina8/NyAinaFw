package mg.sante.qr;

import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.atomic.AtomicBoolean;
import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Envelope;
import com.rabbitmq.client.GetResponse;
import junit.framework.TestCase;

public class QrConsumerTest extends TestCase {
    public void testAcknowledgesOnlyAfterImageExists() throws Exception {
        Path root = Files.createTempDirectory("sante-consumer-");
        AtomicBoolean acknowledged = new AtomicBoolean();
        Path image = root.resolve("patient/42/qrcode/42-qrcode.jpeg");
        GetResponse message = new GetResponse(new Envelope(7, false, "", "sante.patient.qr"),
                null, "42".getBytes(StandardCharsets.UTF_8), 0);
        Channel channel = (Channel) Proxy.newProxyInstance(Channel.class.getClassLoader(),
                new Class<?>[] { Channel.class }, (proxy, method, args) -> {
                    if ("basicGet".equals(method.getName())) return message;
                    if ("basicAck".equals(method.getName())) {
                        assertTrue(Files.isRegularFile(image));
                        assertTrue(Files.size(image) > 0);
                        acknowledged.set(true);
                    }
                    return null;
                });
        assertTrue(new QrConsumer().consumeOne(channel,
                new QrConsumer.Settings(root, "http://localhost:77", true)));
        assertTrue(acknowledged.get());
    }

    public void testEmptyQueueDoesNothing() throws Exception {
        Channel channel = (Channel) Proxy.newProxyInstance(Channel.class.getClassLoader(),
                new Class<?>[] { Channel.class }, (proxy, method, args) -> null);
        assertFalse(new QrConsumer().consumeOne(channel,
                new QrConsumer.Settings(Files.createTempDirectory("sante-empty-"), "http://localhost:77", true)));
    }
}
