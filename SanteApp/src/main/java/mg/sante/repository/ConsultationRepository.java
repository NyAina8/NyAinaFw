package mg.sante.repository;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import mg.sante.db.Database;
import mg.sante.model.ConsultationDetails;
import mg.sante.model.ConsultationFille;
import mg.sante.model.ConsultationMere;
import mg.sante.model.OrdonnanceFille;
import mg.sante.model.OrdonnanceMere;

public class ConsultationRepository {
    private static final String HEADER = "SELECT c.id, p.utilisateur_id AS patient_id, up.nom AS patient_nom, "
            + "m.id AS medecin_id, um.nom AS medecin_nom, e.id AS etablissement_id, "
            + "e.nom AS etablissement_nom, c.date_heure "
            + "FROM consultation_mere c JOIN patient p ON p.id = c.patient_id "
            + "JOIN utilisateur up ON up.id = p.utilisateur_id "
            + "JOIN medecin m ON m.id = c.medecin_id JOIN utilisateur um ON um.id = m.utilisateur_id "
            + "JOIN etablissement e ON e.id = c.etablissement_id ";

    public List<ConsultationMere> forPatient(long patientUserId) {
        List<ConsultationMere> values = new ArrayList<>();
        try (Connection connection = Database.open(); var query = connection.prepareStatement(
                HEADER + "WHERE p.utilisateur_id = ? ORDER BY c.date_heure DESC, c.id DESC")) {
            query.setLong(1, patientUserId);
            try (ResultSet rows = query.executeQuery()) {
                while (rows.next()) values.add(readHeader(rows));
            }
            return values;
        } catch (SQLException e) { throw new IllegalStateException("Consultations indisponibles", e); }
    }

    public ConsultationDetails findById(long id) {
        try (Connection connection = Database.open()) {
            ConsultationMere header;
            try (var query = connection.prepareStatement(HEADER + "WHERE c.id = ?")) {
                query.setLong(1, id);
                try (ResultSet rows = query.executeQuery()) {
                    if (!rows.next()) return null;
                    header = readHeader(rows);
                }
            }
            List<ConsultationFille> measures = new ArrayList<>();
            try (var query = connection.prepareStatement("SELECT cf.id, cf.consultation_id, p.id AS parametre_id, "
                    + "p.libelle, p.unite, cf.valeur FROM consultation_fille cf JOIN parametre p ON p.id = cf.parametre_id "
                    + "WHERE cf.consultation_id = ? ORDER BY p.id")) {
                query.setLong(1, id);
                try (ResultSet rows = query.executeQuery()) {
                    while (rows.next()) measures.add(new ConsultationFille(rows.getLong("id"), id,
                            rows.getLong("parametre_id"), rows.getString("libelle"), rows.getString("unite"),
                            rows.getBigDecimal("valeur")));
                }
            }
            OrdonnanceMere ordonnance;
            try (var query = connection.prepareStatement("SELECT id FROM ordonnance_mere WHERE consultation_id = ?")) {
                query.setLong(1, id);
                try (ResultSet rows = query.executeQuery()) {
                    ordonnance = rows.next() ? new OrdonnanceMere(rows.getLong(1), id) : null;
                }
            }
            List<OrdonnanceFille> lines = new ArrayList<>();
            if (ordonnance != null) {
                try (var query = connection.prepareStatement("SELECT ofi.id, ofi.medicament_id, m.libelle, "
                        + "ofi.posologie, ofi.nb_jours FROM ordonnance_fille ofi JOIN medicament m "
                        + "ON m.id = ofi.medicament_id WHERE ofi.ordonnance_id = ? ORDER BY ofi.id")) {
                    query.setLong(1, ordonnance.id());
                    try (ResultSet rows = query.executeQuery()) {
                        while (rows.next()) lines.add(new OrdonnanceFille(rows.getLong("id"), ordonnance.id(),
                                rows.getLong("medicament_id"), rows.getString("libelle"),
                                rows.getString("posologie"), rows.getInt("nb_jours")));
                    }
                }
            }
            return new ConsultationDetails(header, measures, ordonnance, lines);
        } catch (SQLException e) { throw new IllegalStateException("Consultation indisponible", e); }
    }

    private ConsultationMere readHeader(ResultSet rows) throws SQLException {
        return new ConsultationMere(rows.getLong("id"), rows.getLong("patient_id"),
                rows.getString("patient_nom"), rows.getLong("medecin_id"), rows.getString("medecin_nom"),
                rows.getLong("etablissement_id"), rows.getString("etablissement_nom"),
                rows.getTimestamp("date_heure").toLocalDateTime());
    }
}
