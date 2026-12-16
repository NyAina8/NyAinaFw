package mg.sante.model;
import java.util.List;
public record ConsultationDetails(ConsultationMere consultation, List<ConsultationFille> parametres,
        OrdonnanceMere ordonnance, List<OrdonnanceFille> lignes) {}
