package mg.sante.repository;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import mg.sante.db.Database;
import mg.sante.model.Medicament;

public class MedicamentRepository {
    public List<Medicament> all() {
        List<Medicament> values = new ArrayList<>();
        try (Connection connection = Database.open(); var query = connection.prepareStatement(
                "SELECT id, libelle FROM medicament ORDER BY libelle"); ResultSet rows = query.executeQuery()) {
            while (rows.next()) values.add(new Medicament(rows.getLong(1), rows.getString(2)));
            return values;
        } catch (SQLException e) { throw new IllegalStateException("Medicaments indisponibles", e); }
    }

    public Medicament findById(long id) {
        try (Connection connection = Database.open(); var query = connection.prepareStatement(
                "SELECT id, libelle FROM medicament WHERE id = ?")) {
            query.setLong(1, id);
            try (ResultSet rows = query.executeQuery()) {
                return rows.next() ? new Medicament(rows.getLong(1), rows.getString(2)) : null;
            }
        } catch (SQLException e) { throw new IllegalStateException("Medicament indisponible", e); }
    }

    public long create(String libelle) {
        String value = validate(libelle);
        try (Connection connection = Database.open(); var query = connection.prepareStatement(
                "INSERT INTO medicament (libelle) VALUES (?)", Statement.RETURN_GENERATED_KEYS)) {
            query.setString(1, value);
            query.executeUpdate();
            try (ResultSet keys = query.getGeneratedKeys()) { keys.next(); return keys.getLong(1); }
        } catch (SQLException e) { throw new IllegalArgumentException("Medicament deja existant", e); }
    }

    public boolean update(long id, String libelle) {
        String value = validate(libelle);
        try (Connection connection = Database.open(); var query = connection.prepareStatement(
                "UPDATE medicament SET libelle = ? WHERE id = ?")) {
            query.setString(1, value);
            query.setLong(2, id);
            return query.executeUpdate() == 1;
        } catch (SQLException e) { throw new IllegalArgumentException("Modification impossible", e); }
    }

    public boolean delete(long id) {
        try (Connection connection = Database.open(); var query = connection.prepareStatement(
                "DELETE FROM medicament WHERE id = ?")) {
            query.setLong(1, id);
            return query.executeUpdate() == 1;
        } catch (SQLException e) { throw new IllegalArgumentException("Medicament utilise dans une ordonnance", e); }
    }

    private String validate(String libelle) {
        if (libelle == null || libelle.isBlank() || libelle.trim().length() > 160)
            throw new IllegalArgumentException("Libelle requis (160 caracteres maximum)");
        return libelle.trim();
    }
}
