package mg.sante.security;

import java.lang.reflect.Proxy;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import junit.framework.TestCase;

public class ApiTokenFilterTest extends TestCase {
    public void testRejectsMissingAndAcceptsValidToken() throws Exception {
        ApiTokenFilter filter = new ApiTokenFilter() {
            @Override
            protected String configuredToken() { return "secret-value"; }
        };
        AtomicInteger status = new AtomicInteger();
        AtomicBoolean continued = new AtomicBoolean();
        HttpServletResponse response = (HttpServletResponse) Proxy.newProxyInstance(
                HttpServletResponse.class.getClassLoader(), new Class<?>[] { HttpServletResponse.class },
                (proxy, method, args) -> {
                    if ("sendError".equals(method.getName())) status.set((Integer) args[0]);
                    return null;
                });
        FilterChain chain = (request, servletResponse) -> continued.set(true);

        filter.doFilter(request(null), response, chain);
        assertEquals(401, status.get());
        assertFalse(continued.get());
        filter.doFilter(request("Bearer incorrect"), response, chain);
        assertEquals(401, status.get());
        assertFalse(continued.get());
        filter.doFilter(request("Bearer secret-value"), response, chain);
        assertTrue(continued.get());
    }

    private HttpServletRequest request(String header) {
        return (HttpServletRequest) Proxy.newProxyInstance(HttpServletRequest.class.getClassLoader(),
                new Class<?>[] { HttpServletRequest.class }, (proxy, method, args) ->
                        "getHeader".equals(method.getName()) ? header : null);
    }
}
