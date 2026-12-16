package mg.sante.qr;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Map;
import javax.imageio.ImageIO;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.qrcode.QRCodeWriter;

public final class QrImages {
    private QrImages() {}

    public static Path imagePath(Path root, long id) {
        if (id <= 0) throw new IllegalArgumentException("ID patient invalide");
        return root.resolve("patient").resolve(Long.toString(id)).resolve("qrcode").resolve(id + "-qrcode.jpeg");
    }

    public static void generate(Path root, String phpBaseUrl, long id) throws IOException {
        Path image = imagePath(root, id);
        if (Files.isRegularFile(image) && Files.size(image) > 0) return;
        Files.createDirectories(image.getParent());
        Path temporary = Files.createTempFile(image.getParent(), "qr-", ".jpeg");
        try {
            String value = phpBaseUrl.replaceAll("/+$", "") + "/patients/" + id;
            var bits = new QRCodeWriter().encode(value, BarcodeFormat.QR_CODE, 330, 330,
                    Map.of(EncodeHintType.MARGIN, 2));
            BufferedImage bitmap = new BufferedImage(bits.getWidth(), bits.getHeight(), BufferedImage.TYPE_INT_RGB);
            for (int y = 0; y < bits.getHeight(); y++) {
                for (int x = 0; x < bits.getWidth(); x++) {
                    bitmap.setRGB(x, y, bits.get(x, y) ? Color.BLACK.getRGB() : Color.WHITE.getRGB());
                }
            }
            if (!ImageIO.write(bitmap, "jpeg", temporary.toFile())) throw new IOException("Encodeur JPEG absent");
            Files.move(temporary, image, StandardCopyOption.REPLACE_EXISTING);
        } catch (com.google.zxing.WriterException e) {
            throw new IOException("Code QR impossible", e);
        } finally {
            Files.deleteIfExists(temporary);
        }
    }
}
