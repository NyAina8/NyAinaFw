package mg.sante.qr;

import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import javax.imageio.ImageIO;
import com.google.zxing.BinaryBitmap;
import com.google.zxing.MultiFormatReader;
import com.google.zxing.RGBLuminanceSource;
import com.google.zxing.common.HybridBinarizer;
import junit.framework.TestCase;

public class QrGeneratorTest extends TestCase {
    public void testGeneratedQrContainsPhpUrlAndExistingFileIsSkipped() throws Exception {
        Path root = Files.createTempDirectory("sante-qr-test-");
        QrGenerator.Settings settings = new QrGenerator.Settings("http://localhost/api", "test", root,
                "http://localhost:77/", 60, true);
        QrGenerator generator = new QrGenerator();
        generator.generate(settings, List.of(42L));
        Path imagePath = root.resolve("patient/42/qrcode/42-qrcode.jpeg");
        assertTrue(Files.isRegularFile(imagePath));
        BufferedImage image = ImageIO.read(imagePath.toFile());
        int[] pixels = image.getRGB(0, 0, image.getWidth(), image.getHeight(), null, 0, image.getWidth());
        BinaryBitmap bitmap = new BinaryBitmap(new HybridBinarizer(
                new RGBLuminanceSource(image.getWidth(), image.getHeight(), pixels)));
        assertEquals("http://localhost:77/patients/42", new MultiFormatReader().decode(bitmap).getText());
        long modified = Files.getLastModifiedTime(imagePath).toMillis();
        generator.generate(settings, List.of(42L));
        assertEquals(modified, Files.getLastModifiedTime(imagePath).toMillis());
    }
}
