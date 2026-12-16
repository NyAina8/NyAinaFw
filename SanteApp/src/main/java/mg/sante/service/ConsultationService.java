package mg.sante.service;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import mg.sante.db.Database;
import mg.sante.dto.ConsultationFormDto;

public class ConsultationService {
    public record Ligne(long medicamentId, String posologie, int nbJours) {}

    public long create(ConsultationFormDto form, String doctorEmail, List<Ligne> lines) {
        validate(form, doctorEmail, lines);
        try (Connection connection = Database.open()) {
            connection.setAutoCommit(false);
            try {
                long patientId = lookup(connection, "SELECT id FROM patient WHERE utilisateur_id = ?", form.getPatientId());
                long medecinId = lookupDoctor(connection, doctorEmail);
                long etablissementId = lookup(connection, "SELECT id FROM etablissement WHERE id = ?", form.getEtablissementId());
                if (patientId == 0 || medecinId == 0 || etablissementId == 0)
                    throw new IllegalArgumentException("Patient, medecin ou etablissement inconnu");
                long consultationId;
                try (PreparedStatement insert = connection.prepareStatement(
                        "INSERT INTO consultation_mere (patient_id, medecin_id, etablissement_id) VALUES (?, ?, ?)",
                        Statement.RETURN_GENERATED_KEYS)) {
                    insert.setLong(1, patientId);
                    insert.setLong(2, medecinId);
                    insert.setLong(3, etablissementId);
                    insert.executeUpdate();
                    consultationId = key(insert);
                }
                insertMeasure(connection, consultationId, "pulse", form.getPulse());
                insertMeasure(connection, consultationId, "temperature", form.getTemperature());
                insertMeasure(connection, consultationId, "tension_systolique", form.getTensionSystolique());
                insertMeasure(connection, consultationId, "tension_diastolique", form.getTensionDiastolique());
                insertMeasure(connection, consultationId, "poids", form.getPoids());
                long ordonnanceId;
                try (PreparedStatement insert = connection.prepareStatement(
                        "INSERT INTO ordonnance_mere (consultation_id) VALUES (?)", Statement.RETURN_GENERATED_KEYS)) {
                    insert.setLong(1, consultationId);
                    insert.executeUpdate();
                    ordonnanceId = key(insert);
                }
                try (PreparedStatement insert = connection.prepareStatement(
                        "INSERT INTO ordonnance_fille (ordonnance_id, medicament_id, posologie, nb_jours) VALUES (?, ?, ?, ?)")) {
                    for (Ligne line : lines) {
                        if (lookup(connection, "SELECT id FROM medicament WHERE id = ?", line.medicamentId()) == 0)
                            throw new IllegalArgumentException("Medicament inconnu");
                        insert.setLong(1, ordonnanceId);
                        insert.setLong(2, line.medicamentId());
                        insert.setString(3, line.posologie().trim());
                        insert.setInt(4, line.nbJours());
                        insert.executeUpdate();
                    }
                }
                connection.commit();
                return consultationId;
            } catch (SQLException | RuntimeException e) {
                connection.rollback();
                if (e instanceof SQLException) throw new IllegalArgumentException("Consultation impossible", e);
                throw e;
            }
        } catch (SQLException e) { throw new IllegalStateException("Base indisponible", e); }
    }

    public List<Ligne> parseLines(String[] ids, String[] dosages, String[] days) {
        if (ids == null || dosages == null || days == null || ids.length == 0
                || ids.length != dosages.length || ids.length != days.length || ids.length > 20)
            throw new IllegalArgumentException("Ajouter au moins une ligne d'ordonnance valide");
        List<Ligne> lines = new ArrayList<>();
        try {
            for (int i = 0; i < ids.length; i++) {
                lines.add(new Ligne(Long.parseLong(ids[i]), dosages[i], Integer.parseInt(days[i])));
            }
        } catch (NumberFormatException e) { throw new IllegalArgumentException("Medicament ou duree invalide", e); }
        return lines;
    }

    private void validate(ConsultationFormDto form, String doctorEmail, List<Ligne> lines) {
        if (form == null || form.getPatientId() == null || form.getPatientId() <= 0
                || form.getEtablissementId() == null || form.getEtablissementId() <= 0
                || doctorEmail == null || doctorEmail.isBlank())
            throw new IllegalArgumentException("Patient, etablissement et medecin requis");
        measure(form.getPulse(), "Pouls");
        measure(form.getTemperature(), "Temperature");
        measure(form.getTensionSystolique(), "Tension systolique");
        measure(form.getTensionDiastolique(), "Tension diastolique");
        measure(form.getPoids(), "Poids");
        if (lines == null || lines.isEmpty() || lines.size() > 20)
            throw new IllegalArgumentException("Ajouter une ligne d'ordonnance");
        for (Ligne line : lines) {
            if (line.medicamentId() <= 0 || line.posologie() == null || line.posologie().isBlank()
                    || line.posologie().trim().length() > 300 || line.nbJours() < 1 || line.nbJours() > 365)
                throw new IllegalArgumentException("Ligne d'ordonnance invalide");
        }
    }

    private void measure(Double value, String label) {
        if (value == null || !Double.isFinite(value) || value <= 0 || value > 10000)
            throw new IllegalArgumentException(label + " invalide");
    }

    private long lookup(Connection connection, String sql, long id) throws SQLException {
        try (PreparedStatement query = connection.prepareStatement(sql)) {
            query.setLong(1, id);
            try (ResultSet rows = query.executeQuery()) { return rows.next() ? rows.getLong(1) : 0; }
        }
    }

    private long lookupDoctor(Connection connection, String email) throws SQLException {
        try (PreparedStatement query = connection.prepareStatement(
                "SELECT m.id FROM medecin m JOIN utilisateur u ON u.id = m.utilisateur_id "
                + "JOIN role r ON r.id = u.role_id WHERE u.email = ? AND r.nom = 'medecin'")) {
            query.setString(1, email.trim().toLowerCase());
            try (ResultSet rows = query.executeQuery()) { return rows.next() ? rows.getLong(1) : 0; }
        }
    }

    private void insertMeasure(Connection connection, long consultationId, String code, Double value) throws SQLException {
        try (PreparedStatement insert = connection.prepareStatement(
                "INSERT INTO consultation_fille (consultation_id, parametre_id, valeur) "
                + "SELECT ?, id, ? FROM parametre WHERE code = ?")) {
            insert.setLong(1, consultationId);
            insert.setBigDecimal(2, BigDecimal.valueOf(value));
            insert.setString(3, code);
            if (insert.executeUpdate() != 1) throw new SQLException("Parametre absent: " + code);
        }
    }

    private long key(PreparedStatement insert) throws SQLException {
        try (ResultSet keys = insert.getGeneratedKeys()) {
            if (!keys.next()) throw new SQLException("Identifiant absent");
            return keys.getLong(1);
        }
    }
}
