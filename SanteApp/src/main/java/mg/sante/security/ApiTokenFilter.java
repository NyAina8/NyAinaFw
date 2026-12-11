package mg.sante.security;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class ApiTokenFilter implements Filter {
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        String configured = configuredToken();
        if (configured == null || configured.isBlank()) {
            httpResponse.sendError(HttpServletResponse.SC_SERVICE_UNAVAILABLE, "API non configuree");
            return;
        }
        String header = httpRequest.getHeader("Authorization");
        String provided = header != null && header.startsWith("Bearer ") ? header.substring(7) : "";
        if (!MessageDigest.isEqual(configured.getBytes(StandardCharsets.UTF_8),
                provided.getBytes(StandardCharsets.UTF_8))) {
            httpResponse.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Jeton API requis");
            return;
        }
        httpResponse.setHeader("Cache-Control", "no-store");
        chain.doFilter(request, response);
    }

    protected String configuredToken() {
        return System.getenv("SANTE_API_TOKEN");
    }
}
