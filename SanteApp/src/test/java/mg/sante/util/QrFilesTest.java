package mg.sante.util;

import java.nio.file.Files;
import java.nio.file.Path;
import junit.framework.TestCase;

public class QrFilesTest extends TestCase {
    public void testPendingUntilConsumerWritesFile() throws Exception {
        Path root = Files.createTempDirectory("sante-qr-files-");
        System.setProperty("sante.qr.dir", root.toString());
        try {
            Path image = QrFiles.image(987654321L);
            assertFalse(QrFiles.isReady(987654321L));
            Files.createDirectories(image.getParent());
            Files.write(image, new byte[] { 1, 2, 3 });
            assertTrue(QrFiles.isReady(987654321L));
        } finally {
            System.clearProperty("sante.qr.dir");
        }
    }
}
