package mg.sante.model;
public record OrdonnanceFille(long id, long ordonnanceId, long medicamentId,
        String medicament, String posologie, int nbJours) {}
