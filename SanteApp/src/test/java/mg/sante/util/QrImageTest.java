package mg.sante.util;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import javax.imageio.ImageIO;
import com.google.zxing.BinaryBitmap;
import com.google.zxing.MultiFormatReader;
import com.google.zxing.RGBLuminanceSource;
import com.google.zxing.common.HybridBinarizer;
import junit.framework.TestCase;

public class QrImageTest extends TestCase {
    public void testJpegDecodesToPatientUrl() throws Exception {
        String url = QrUrls.scanUrl(null, 1);
        BufferedImage image = ImageIO.read(new ByteArrayInputStream(QrImage.jpeg(url)));
        assertNotNull(image);
        int[] pixels = image.getRGB(0, 0, image.getWidth(), image.getHeight(), null, 0, image.getWidth());
        BinaryBitmap bitmap = new BinaryBitmap(new HybridBinarizer(
                new RGBLuminanceSource(image.getWidth(), image.getHeight(), pixels)));
        assertEquals(url, new MultiFormatReader().decode(bitmap).getText());
    }
}
