package mg.sante.qr;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.imageio.ImageIO;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.qrcode.QRCodeWriter;

public final class QrGenerator {
    private final HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
    private final ObjectMapper json = new ObjectMapper();

    public static void main(String[] args) throws Exception {
        Settings settings = Settings.parse(args);
        QrGenerator generator = new QrGenerator();
        do {
            generator.sync(settings);
            if (settings.once()) break;
            Thread.sleep(Duration.ofSeconds(settings.intervalSeconds()));
        } while (!Thread.currentThread().isInterrupted());
    }

    public void sync(Settings settings) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder(URI.create(settings.apiUrl()))
                .timeout(Duration.ofSeconds(30))
                .header("Authorization", "Bearer " + settings.token())
                .header("Accept", "application/json")
                .GET().build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) throw new IOException("API patients: HTTP " + response.statusCode());
        JsonNode root = json.readTree(response.body());
        if (!root.isArray()) throw new IOException("Liste JSON attendue");
        List<Long> ids = new ArrayList<>();
        for (JsonNode patient : root) {
            JsonNode id = patient.get("id");
            if (id == null || !id.canConvertToLong() || id.asLong() <= 0) throw new IOException("ID patient invalide");
            ids.add(id.asLong());
        }
        generate(settings, ids);
    }

    public void generate(Settings settings, List<Long> ids) throws IOException {
        generate(settings.output(), settings.phpBaseUrl(), ids);
    }

    public void generate(Path output, String phpBaseUrl, List<Long> ids) throws IOException {
        for (long id : ids) {
            if (id <= 0) throw new IOException("ID patient invalide");
            Path directory = output.resolve("patient").resolve(Long.toString(id)).resolve("qrcode");
            Path image = directory.resolve(id + "-qrcode.jpeg");
            if (Files.isRegularFile(image) && Files.size(image) > 0) continue;
            Files.createDirectories(directory);
            Path temporary = Files.createTempFile(directory, "qr-", ".jpeg");
            try {
                writeQr(phpBaseUrl.replaceAll("/+$", "") + "/patients/" + id, temporary);
                Files.move(temporary, image, StandardCopyOption.REPLACE_EXISTING);
            } finally {
                Files.deleteIfExists(temporary);
            }
        }
    }

    private void writeQr(String value, Path output) throws IOException {
        try {
            var bits = new QRCodeWriter().encode(value, BarcodeFormat.QR_CODE, 330, 330,
                    Map.of(EncodeHintType.MARGIN, 2));
            BufferedImage image = new BufferedImage(bits.getWidth(), bits.getHeight(), BufferedImage.TYPE_INT_RGB);
            for (int y = 0; y < bits.getHeight(); y++) {
                for (int x = 0; x < bits.getWidth(); x++) {
                    image.setRGB(x, y, bits.get(x, y) ? Color.BLACK.getRGB() : Color.WHITE.getRGB());
                }
            }
            if (!ImageIO.write(image, "jpeg", output.toFile())) throw new IOException("Encodeur JPEG absent");
        } catch (com.google.zxing.WriterException e) {
            throw new IOException("Code QR impossible", e);
        }
    }

    public record Settings(String apiUrl, String token, Path output, String phpBaseUrl,
            long intervalSeconds, boolean once) {
        public static Settings parse(String[] args) {
            String api = null;
            Path output = null;
            String php = null;
            long interval = 60;
            boolean once = false;
            for (int i = 0; i < args.length; i++) {
                switch (args[i]) {
                    case "--api-url" -> api = args[++i];
                    case "--output" -> output = Path.of(args[++i]);
                    case "--php-base" -> php = args[++i];
                    case "--interval" -> interval = Long.parseLong(args[++i]);
                    case "--once" -> once = true;
                    default -> throw new IllegalArgumentException("Option inconnue: " + args[i]);
                }
            }
            String token = System.getenv("SANTE_API_TOKEN");
            if (api == null || output == null || php == null || token == null || token.isBlank()
                    || interval < 1 || !api.startsWith("http") || !php.startsWith("http")) {
                throw new IllegalArgumentException("--api-url, --output, --php-base et SANTE_API_TOKEN sont requis");
            }
            return new Settings(api, token, output, php, interval, once);
        }
    }
}
