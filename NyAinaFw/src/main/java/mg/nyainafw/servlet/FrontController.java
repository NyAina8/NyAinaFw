package mg.nyainafw.servlet;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.Map;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import mg.nyainafw.err.UrlNotSupportedException;
import mg.nyainafw.mapping.UrlHTTPMethod;
import mg.nyainafw.mapping.UrlKey;
import mg.nyainafw.mapping.UrlProcessor;
import mg.nyainafw.model.ApiResponse;
import mg.nyainafw.model.ModelView;
import mg.nyainafw.servlet.listener.FrontServletContextListener;
import mg.nyainafw.util.JsonSerializer;

@MultipartConfig(maxFileSize = 10 * 1024 * 1024, maxRequestSize = 11 * 1024 * 1024)
public class FrontController extends HttpServlet {
    private UrlProcessor urlProcessor;
    private String userSessionKey;
    private String roleSessionKey;
    private final AuthenticationChecker authenticationChecker = new AuthenticationChecker();

    @Override
    public void init() throws ServletException {
        urlProcessor = (UrlProcessor) getServletContext()
                .getAttribute(FrontServletContextListener.URL_PROCESSOR_ATTR);
        if (urlProcessor == null) {
            throw new ServletException("UrlProcessor introuvable dans le ServletContext");
        }
        userSessionKey = (String) getServletContext().getAttribute(FrontServletContextListener.USER_SESSION_KEY_ATTR);
        roleSessionKey = (String) getServletContext().getAttribute(FrontServletContextListener.ROLE_SESSION_KEY_ATTR);
    }
    private Object executeRequest(HttpServletRequest request, UrlKey url)
            throws UrlNotSupportedException, ReflectiveOperationException, ServletException, IOException {
        return urlProcessor.executeRequest(url, request);
    }

    private String getRequestedUrl(HttpServletRequest request) {
        String uri = request.getRequestURI();
        String context = request.getContextPath();
        return uri.substring(context.length());
    }

    private void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (getRequestedUrl(request).startsWith("/assets/")) {
            request.getServletContext().getNamedDispatcher("default").forward(request, response);
            return;
        }
        response.setContentType("text/html");
        try {
            UrlKey url = new UrlKey(getRequestedUrl(request), UrlHTTPMethod.buildUrlHTTPMethod(request.getMethod()));
            int authStatus = authenticationChecker.checkStatus(urlProcessor, url, request,
                    userSessionKey, roleSessionKey);
            if (authStatus != HttpServletResponse.SC_OK) {
                response.sendError(authStatus, authStatus == HttpServletResponse.SC_UNAUTHORIZED
                        ? "Connexion requise" : "Role insuffisant");
                return;
            }
            Object result = executeRequest(request, url);
            if (result instanceof ModelView) {
                ModelView modelView = (ModelView) result;
                if (modelView.getRedirectTo() != null) {
                    String path = modelView.getRedirectTo();
                    if (!path.startsWith("/") || path.startsWith("//")) {
                        throw new IllegalArgumentException("Redirection locale attendue");
                    }
                    response.sendRedirect(request.getContextPath() + path);
                } else {
                    forwardToView(request, response, modelView);
                }
            } else if (result instanceof ApiResponse) {
                ApiResponse apiResponse = (ApiResponse) result;
                writeApiResponse(response, apiResponse);
            } else {
                PrintWriter out = response.getWriter();
                printDebugPage(request, out, result);
            }
        } catch (UrlNotSupportedException e) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            PrintWriter out = response.getWriter();
            printError(out, e.toString());
        } catch (ReflectiveOperationException e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            PrintWriter out = response.getWriter();
            printError(out, e.getMessage());
            e.printStackTrace();
        } catch (RuntimeException e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            PrintWriter out = response.getWriter();
            printError(out, e.getMessage());
            e.printStackTrace();
        }
    }

    private void forwardToView(HttpServletRequest request, HttpServletResponse response, ModelView modelView)
            throws ServletException, IOException {
        for (Map.Entry<String, Object> entry : modelView.getData().entrySet()) {
            request.setAttribute(entry.getKey(), entry.getValue());
        }

        request.getRequestDispatcher(buildJspPath(modelView.getViewName()))
                .forward(request, response);
    }

    private void writeApiResponse(HttpServletResponse response, ApiResponse apiResponse) throws IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().print(JsonSerializer.toJson(apiResponse.getData()));
    }
    
    private String buildJspPath(String viewName) {
        if (viewName == null || viewName.isBlank()) {
            return "/index.jsp";
        }

        String path = viewName.startsWith("/") ? viewName : "/" + viewName;
        return path.endsWith(".jsp") ? path : path + ".jsp";
    }

    private void printDebugPage(HttpServletRequest request, PrintWriter out, Object result) {
        out.println("<html><body>");
        out.println("<h1>Bienvenue dans NyAina-FrameWork</h1>");
        out.println("<p>URL demandee : " + request.getRequestURL() + "</p>");
        if (result != null) {
            out.println("<h2>Resultat :</h2>");
            out.println("<p>" + result + "</p>");
        }
        printControllers(out);
        printMappings(out);
        out.println("</body></html>");
    }

    private void printControllers(PrintWriter out) {
        out.println("<h2>Liste des controllers :</h2>");
        urlProcessor.getControllerClasses()
                .forEach(controller -> out.println("<p>" + controller.getName() + "</p>"));
    }

    private void printMappings(PrintWriter out) {
        out.println("<h2>Liste des URLs :</h2>");
        urlProcessor.getUrlMapps()
                .forEach((key, value) -> out.println("<p>" + key + " : " + value + "</p>"));
    }

    private void printError(PrintWriter out, String message) {
        out.println("<html><body>");
        out.println("<pre>" + message + "</pre>");
        out.println("</body></html>");
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }
}
