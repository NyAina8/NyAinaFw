package mg.sante.service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import mg.sante.db.Database;
import mg.sante.model.Utilisateur;

public class UtilisateurService {
    public Utilisateur findByEmail(String email) {
        if (email == null) return null;
        String sql = "SELECT u.id, u.nom, u.email, r.nom AS role FROM utilisateur u JOIN role r ON r.id = u.role_id WHERE u.email = ?";
        try (Connection connection = Database.open(); PreparedStatement query = connection.prepareStatement(sql)) {
            query.setString(1, email.trim().toLowerCase());
            try (ResultSet result = query.executeQuery()) {
                return result.next() ? new Utilisateur(result.getLong("id"), result.getString("nom"),
                        result.getString("email"), result.getString("role")) : null;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Lecture utilisateur impossible", e);
        }
    }
}
