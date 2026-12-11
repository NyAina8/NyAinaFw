package mg.sante.qr;

import java.net.InetSocketAddress;
import java.nio.file.Files;
import java.nio.file.Path;
import com.sun.net.httpserver.HttpServer;
import junit.framework.TestCase;

public class QrGeneratorHttpTest extends TestCase {
    public void testFetchesPatientListWithBearerToken() throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/api/patients", exchange -> {
            assertEquals("Bearer test-token", exchange.getRequestHeaders().getFirst("Authorization"));
            byte[] body = "[{\"id\":7,\"nom\":\"Test\"}]".getBytes(java.nio.charset.StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(200, body.length);
            try (var output = exchange.getResponseBody()) {
                output.write(body);
            }
        });
        server.start();
        try {
            Path output = Files.createTempDirectory("sante-qr-http-");
            var settings = new QrGenerator.Settings("http://127.0.0.1:" + server.getAddress().getPort()
                    + "/api/patients", "test-token", output, "http://localhost:77", 60, true);
            new QrGenerator().sync(settings);
            assertTrue(Files.isRegularFile(output.resolve("patient/7/qrcode/7-qrcode.jpeg")));
        } finally {
            server.stop(0);
        }
    }
}
