package mg.sante.qr;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Comparator;
import java.util.Set;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

public final class QrSync {
    private final HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
    private final ObjectMapper json = new ObjectMapper();

    public static void main(String[] args) throws Exception {
        Settings settings = Settings.parse(args);
        QrSync generator = new QrSync();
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
        if (ids.isEmpty()) return;
        generate(settings, ids);
        removeOrphans(settings.output(), new HashSet<>(ids));
    }

    public void generate(Settings settings, List<Long> ids) throws IOException {
        generate(settings.output(), settings.phpBaseUrl(), ids);
    }

    public void generate(Path output, String phpBaseUrl, List<Long> ids) throws IOException {
        for (long id : ids) {
            if (id <= 0) throw new IOException("ID patient invalide");
            QrImages.generate(output, phpBaseUrl, id);
        }
    }

    private void removeOrphans(Path output, Set<Long> ids) throws IOException {
        Path patientRoot = output.resolve("patient");
        if (!Files.isDirectory(patientRoot)) return;
        try (var folders = Files.list(patientRoot)) {
            for (Path folder : folders.toList()) {
                if (!Files.isDirectory(folder, java.nio.file.LinkOption.NOFOLLOW_LINKS)) continue;
                long id;
                try { id = Long.parseLong(folder.getFileName().toString()); }
                catch (NumberFormatException e) { continue; }
                if (id <= 0 || ids.contains(id)) continue;
                try (var paths = Files.walk(folder)) {
                    for (Path path : paths.sorted(Comparator.reverseOrder()).toList()) Files.delete(path);
                }
            }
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
