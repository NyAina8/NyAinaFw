package mg.sante.controller;

import jakarta.servlet.http.HttpServletRequest;
import mg.nyainafw.annotation.Authentification;
import mg.nyainafw.annotation.MyController;
import mg.nyainafw.annotation.UrlMapping;
import mg.nyainafw.mapping.UrlHTTPMethod;
import mg.nyainafw.model.ModelView;
import mg.nyainafw.model.MySession;
import mg.sante.model.Utilisateur;
import mg.sante.dto.LoginForm;
import mg.sante.service.AuthService;
import mg.sante.service.UtilisateurService;

@MyController
public class AuthController {
    private final AuthService auth = new AuthService();
    private final UtilisateurService utilisateurs = new UtilisateurService();

    @UrlMapping("/")
    public ModelView index() {
        return ModelView.redirect("/login");
    }

    @UrlMapping("/login")
    public ModelView loginPage() {
        return new ModelView("/WEB-INF/views/login");
    }

    @UrlMapping(value = "/login", httpMethod = UrlHTTPMethod.POST)
    public ModelView login(LoginForm loginForm, MySession session, HttpServletRequest request) {
        Utilisateur user = auth.auth(loginForm.getEmail(), loginForm.getPassword())
                ? utilisateurs.findByEmail(loginForm.getEmail()) : null;
        if (user == null) {
            ModelView view = new ModelView("/WEB-INF/views/login");
            view.addObject("error", "Email ou mot de passe incorrect.");
            return view;
        }
        request.changeSessionId();
        session.setAttribute("email", user.getEmail());
        session.setAttribute("role", user.getRole());
        return ModelView.redirect("/home");
    }

    @UrlMapping("/home")
    @Authentification
    public ModelView home(MySession session) {
        Utilisateur user = utilisateurs.findByEmail((String) session.getAttribute("email"));
        if (user == null) {
            session.destroy();
            return ModelView.redirect("/login");
        }
        ModelView view = new ModelView("/WEB-INF/views/home");
        view.addObject("user", user);
        return view;
    }

    @UrlMapping(value = "/logout", httpMethod = UrlHTTPMethod.POST)
    public ModelView logout(MySession session) {
        session.destroy();
        return ModelView.redirect("/login");
    }
}
