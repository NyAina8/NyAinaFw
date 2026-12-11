package mg.sante.util;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Map;
import javax.imageio.ImageIO;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.qrcode.QRCodeWriter;

public final class QrImage {
    private QrImage() { }

    public static byte[] jpeg(String targetUrl) throws IOException {
        try {
            var bits = new QRCodeWriter().encode(targetUrl, BarcodeFormat.QR_CODE, 330, 330,
                    Map.of(EncodeHintType.MARGIN, 2));
            BufferedImage image = new BufferedImage(bits.getWidth(), bits.getHeight(), BufferedImage.TYPE_INT_RGB);
            for (int y = 0; y < bits.getHeight(); y++) {
                for (int x = 0; x < bits.getWidth(); x++) {
                    image.setRGB(x, y, bits.get(x, y) ? Color.BLACK.getRGB() : Color.WHITE.getRGB());
                }
            }
            ByteArrayOutputStream output = new ByteArrayOutputStream();
            if (!ImageIO.write(image, "jpeg", output)) throw new IOException("Encodeur JPEG absent");
            return output.toByteArray();
        } catch (WriterException e) {
            throw new IOException("Code QR impossible", e);
        }
    }
}
