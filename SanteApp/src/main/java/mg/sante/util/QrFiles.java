package mg.sante.util;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class QrFiles {
    private QrFiles() { }

    public static Path root() {
        String testRoot = System.getProperty("sante.qr.dir");
        if (testRoot != null) return Path.of(testRoot);
        String configured = System.getenv("SANTE_QR_DIR");
        return Path.of(configured == null || configured.isBlank()
                ? System.getProperty("java.io.tmpdir") + "/nyainafw-sante-qr" : configured);
    }

    public static Path image(long patientId) {
        return root().resolve("patient").resolve(Long.toString(patientId))
                .resolve("qrcode").resolve(patientId + "-qrcode.jpeg");
    }

    public static boolean isReady(long patientId) {
        try {
            Path image = image(patientId);
            return Files.isRegularFile(image) && Files.size(image) > 0;
        } catch (IOException e) {
            return false;
        }
    }
}
