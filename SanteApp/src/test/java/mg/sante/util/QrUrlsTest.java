package mg.sante.util;

import junit.framework.TestCase;

public class QrUrlsTest extends TestCase {
    public void testBuildImageUrl() {
        assertEquals("http://localhost:77/patient/42/qrcode/42-qrcode.jpeg",
                QrUrls.imageUrl("http://localhost:77/", 42));
        assertNull(QrUrls.imageUrl(null, 42));
    }

    public void testScanUrlUsesPort77ByDefault() {
        assertEquals("http://localhost:77/patients/42", QrUrls.scanUrl(null, 42));
        assertEquals("https://sante.example/patients/42",
                QrUrls.scanUrl("https://sante.example/", 42));
    }
}
