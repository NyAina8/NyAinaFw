package mg.sante.model;
import java.time.LocalDateTime;
public record ConsultationMere(long id, long patientId, String patientNom, long medecinId,
        String medecinNom, long etablissementId, String etablissementNom, LocalDateTime dateHeure) {}
