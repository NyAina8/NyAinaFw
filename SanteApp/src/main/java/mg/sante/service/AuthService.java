package mg.sante.service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import mg.sante.db.Database;
import mg.sante.model.Utilisateur;
import mg.sante.util.Passwords;

public class AuthService {
    public boolean auth(String email, String password) {
        return authenticate(email, password) != null;
    }

    public Utilisateur authenticate(String email, String password) {
        if (email == null || password == null) return null;
        String sql = "SELECT u.id, u.nom, u.email, u.password_hash, r.nom AS role FROM utilisateur u JOIN role r ON r.id = u.role_id WHERE u.email = ?";
        try (Connection connection = Database.open(); PreparedStatement query = connection.prepareStatement(sql)) {
            query.setString(1, email.trim().toLowerCase());
            try (ResultSet result = query.executeQuery()) {
                if (!result.next() || !Passwords.matches(password, result.getString("password_hash"))) return null;
                return new Utilisateur(result.getLong("id"), result.getString("nom"),
                        result.getString("email"), result.getString("role"));
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Connexion impossible", e);
        }
    }
}
