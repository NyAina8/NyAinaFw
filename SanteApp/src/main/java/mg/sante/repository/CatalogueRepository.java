package mg.sante.repository;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import mg.sante.db.Database;
import mg.sante.model.Etablissement;
import mg.sante.model.Parametre;

public class CatalogueRepository {
    public List<Etablissement> etablissements() {
        List<Etablissement> values = new ArrayList<>();
        try (Connection connection = Database.open(); var query = connection.prepareStatement(
                "SELECT id, nom FROM etablissement ORDER BY nom"); ResultSet rows = query.executeQuery()) {
            while (rows.next()) values.add(new Etablissement(rows.getLong(1), rows.getString(2)));
            return values;
        } catch (SQLException e) { throw new IllegalStateException("Etablissements indisponibles", e); }
    }

    public List<Parametre> parametres() {
        List<Parametre> values = new ArrayList<>();
        try (Connection connection = Database.open(); var query = connection.prepareStatement(
                "SELECT id, code, libelle, unite FROM parametre ORDER BY id"); ResultSet rows = query.executeQuery()) {
            while (rows.next()) values.add(new Parametre(rows.getLong(1), rows.getString(2),
                    rows.getString(3), rows.getString(4)));
            return values;
        } catch (SQLException e) { throw new IllegalStateException("Parametres indisponibles", e); }
    }
}
