package mg.sante.qr;

import java.net.InetSocketAddress;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.atomic.AtomicReference;
import com.sun.net.httpserver.HttpServer;
import junit.framework.TestCase;

public class QrSyncHttpTest extends TestCase {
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
            var settings = new QrSync.Settings("http://127.0.0.1:" + server.getAddress().getPort()
                    + "/api/patients", "test-token", output, "http://localhost:77", 60, true);
            new QrSync().sync(settings);
            assertTrue(Files.isRegularFile(output.resolve("patient/7/qrcode/7-qrcode.jpeg")));
        } finally {
            server.stop(0);
        }
    }

    public void testRemovesOrphanButKeepsFilesWhenApiEmpty() throws Exception {
        AtomicReference<String> body = new AtomicReference<>("[{\"id\":7}]");
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/api", exchange -> {
            byte[] response = body.get().getBytes(java.nio.charset.StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(200, response.length);
            try (var stream = exchange.getResponseBody()) { stream.write(response); }
        });
        server.start();
        try {
            Path root = Files.createTempDirectory("sante-orphans-");
            Path orphan = root.resolve("patient/8/qrcode/8-qrcode.jpeg");
            Path other = root.resolve("patient/notes/keep.txt");
            Files.createDirectories(orphan.getParent());
            Files.createDirectories(other.getParent());
            Files.writeString(orphan, "ancien");
            Files.writeString(other, "garder");
            var settings = new QrSync.Settings("http://127.0.0.1:" + server.getAddress().getPort() + "/api",
                    "test", root, "http://localhost:77", 60, true);
            new QrSync().sync(settings);
            assertFalse(Files.exists(orphan.getParent().getParent()));
            assertTrue(Files.exists(other));
            Path current = QrImages.imagePath(root, 7);
            assertTrue(Files.exists(current));
            body.set("[]");
            new QrSync().sync(settings);
            assertTrue(Files.exists(current));
        } finally { server.stop(0); }
    }
}
