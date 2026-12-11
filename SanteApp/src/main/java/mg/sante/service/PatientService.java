package mg.sante.service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import mg.sante.db.Database;
import mg.sante.dto.PatientForm;
import mg.sante.model.Utilisateur;
import mg.sante.util.Passwords;

public class PatientService {
    public List<Utilisateur> getAllPatients() {
        List<Utilisateur> patients = new ArrayList<>();
        String sql = "SELECT u.id, u.nom, u.email FROM patient p JOIN utilisateur u ON u.id = p.utilisateur_id ORDER BY u.nom";
        try (Connection connection = Database.open(); PreparedStatement query = connection.prepareStatement(sql);
                ResultSet result = query.executeQuery()) {
            while (result.next()) patients.add(readPatient(result));
            return patients;
        } catch (SQLException e) {
            throw new IllegalStateException("Liste des patients impossible", e);
        }
    }

    public Utilisateur findById(long id) {
        String sql = "SELECT u.id, u.nom, u.email FROM patient p JOIN utilisateur u ON u.id = p.utilisateur_id WHERE u.id = ?";
        try (Connection connection = Database.open(); PreparedStatement query = connection.prepareStatement(sql)) {
            query.setLong(1, id);
            try (ResultSet result = query.executeQuery()) {
                return result.next() ? readPatient(result) : null;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Lecture patient impossible", e);
        }
    }

    public long create(PatientForm form) {
        validate(form, true);
        try (Connection connection = Database.open()) {
            connection.setAutoCommit(false);
            try (PreparedStatement user = connection.prepareStatement(
                    "INSERT INTO utilisateur (nom, email, password_hash, role_id) VALUES (?, ?, ?, 2)",
                    Statement.RETURN_GENERATED_KEYS)) {
                user.setString(1, form.getNom().trim());
                user.setString(2, normalizeEmail(form.getEmail()));
                user.setString(3, Passwords.hash(form.getPassword()));
                user.executeUpdate();
                long id;
                try (ResultSet keys = user.getGeneratedKeys()) {
                    keys.next();
                    id = keys.getLong(1);
                }
                try (PreparedStatement patient = connection.prepareStatement("INSERT INTO patient (utilisateur_id) VALUES (?)")) {
                    patient.setLong(1, id);
                    patient.executeUpdate();
                }
                connection.commit();
                return id;
            } catch (Exception e) {
                connection.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new IllegalArgumentException("Email deja utilise ou enregistrement impossible", e);
        }
    }

    public boolean update(long id, PatientForm form) {
        validate(form, false);
        boolean changePassword = form.getPassword() != null && !form.getPassword().isBlank();
        String sql = changePassword
                ? "UPDATE utilisateur SET nom = ?, email = ?, password_hash = ? WHERE id = ? AND role_id = 2 AND EXISTS (SELECT 1 FROM patient WHERE utilisateur_id = ?)"
                : "UPDATE utilisateur SET nom = ?, email = ? WHERE id = ? AND role_id = 2 AND EXISTS (SELECT 1 FROM patient WHERE utilisateur_id = ?)";
        try (Connection connection = Database.open(); PreparedStatement update = connection.prepareStatement(sql)) {
            update.setString(1, form.getNom().trim());
            update.setString(2, normalizeEmail(form.getEmail()));
            int index = 3;
            if (changePassword) update.setString(index++, Passwords.hash(form.getPassword()));
            update.setLong(index++, id);
            update.setLong(index, id);
            return update.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new IllegalArgumentException("Email deja utilise ou modification impossible", e);
        }
    }

    public boolean delete(long id) {
        try (Connection connection = Database.open(); PreparedStatement delete = connection.prepareStatement(
                "DELETE FROM utilisateur WHERE id = ? AND role_id = 2 AND EXISTS (SELECT 1 FROM patient WHERE utilisateur_id = ?)")) {
            delete.setLong(1, id);
            delete.setLong(2, id);
            return delete.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new IllegalStateException("Suppression impossible", e);
        }
    }

    private Utilisateur readPatient(ResultSet result) throws SQLException {
        return new Utilisateur(result.getLong("id"), result.getString("nom"), result.getString("email"), "patient");
    }

    private void validate(PatientForm form, boolean passwordRequired) {
        if (form == null || form.getNom() == null || form.getNom().trim().isEmpty() || form.getNom().length() > 120)
            throw new IllegalArgumentException("Nom invalide");
        String email = form.getEmail();
        if (email == null || email.length() > 254 || !email.trim().matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$"))
            throw new IllegalArgumentException("Email invalide");
        String password = form.getPassword();
        if (passwordRequired && (password == null || password.length() < 12))
            throw new IllegalArgumentException("Mot de passe: 12 caracteres minimum");
        if (password != null && !password.isBlank() && password.length() < 12)
            throw new IllegalArgumentException("Mot de passe: 12 caracteres minimum");
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase();
    }
}
