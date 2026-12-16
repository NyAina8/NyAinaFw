package mg.sante.model;
import java.math.BigDecimal;
public record ConsultationFille(long id, long consultationId, long parametreId,
        String libelle, String unite, BigDecimal valeur) {}
