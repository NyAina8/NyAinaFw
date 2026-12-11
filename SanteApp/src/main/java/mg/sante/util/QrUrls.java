package mg.sante.util;

public final class QrUrls {
    public static final String DEFAULT_SCAN_BASE_URL = "http://localhost:77";

    private QrUrls() { }

    public static String imageUrl(String baseUrl, long patientId) {
        if (baseUrl == null || baseUrl.isBlank()) return null;
        return baseUrl.replaceAll("/+$", "") + "/patient/" + patientId
                + "/qrcode/" + patientId + "-qrcode.jpeg";
    }

    public static String scanUrl(String baseUrl, long patientId) {
        String base = baseUrl == null || baseUrl.isBlank() ? DEFAULT_SCAN_BASE_URL : baseUrl;
        return base.replaceAll("/+$", "") + "/patients/" + patientId;
    }
}
