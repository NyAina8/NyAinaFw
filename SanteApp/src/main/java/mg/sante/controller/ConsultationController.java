package mg.sante.controller;

import jakarta.servlet.http.HttpServletRequest;
import mg.nyainafw.annotation.Authentification;
import mg.nyainafw.annotation.MyController;
import mg.nyainafw.annotation.Role;
import mg.nyainafw.annotation.UrlMapping;
import mg.nyainafw.mapping.UrlHTTPMethod;
import mg.nyainafw.model.ApiResponse;
import mg.nyainafw.model.ModelView;
import mg.nyainafw.model.MySession;
import mg.sante.dto.ConsultationFormDto;
import mg.sante.model.ConsultationDetails;
import mg.sante.repository.CatalogueRepository;
import mg.sante.repository.ConsultationRepository;
import mg.sante.repository.MedicamentRepository;
import mg.sante.service.ConsultationService;
import mg.sante.service.PatientService;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@MyController
public class ConsultationController {
    private final PatientService patients = new PatientService();
    private final CatalogueRepository catalogues = new CatalogueRepository();
    private final MedicamentRepository medicaments = new MedicamentRepository();
    private final ConsultationRepository consultations = new ConsultationRepository();
    private final ConsultationService service = new ConsultationService();

    @UrlMapping("/consultations/new")
    @Authentification @Role("medecin")
    public ModelView showConsultationForm(Long patientId) { return form(patientId, null); }

    @UrlMapping(value = "/consultations/create", httpMethod = UrlHTTPMethod.POST)
    @Authentification @Role("medecin")
    public ModelView create(ConsultationFormDto consultationFormDto, MySession session, HttpServletRequest request) {
        try {
            List<ConsultationService.Ligne> lines = service.parseLines(request.getParameterValues("medicamentId"),
                    request.getParameterValues("posologie"), request.getParameterValues("nbJours"));
            long id = service.create(consultationFormDto, (String) session.getAttribute("email"), lines);
            return ModelView.redirect("/consultations/detail?id=" + id);
        } catch (IllegalArgumentException e) {
            return form(consultationFormDto.getPatientId(), e.getMessage());
        }
    }

    @UrlMapping("/consultations/detail")
    @Authentification @Role("medecin")
    public ModelView detail(Long id) {
        ConsultationDetails details = id == null ? null : consultations.findById(id);
        if (details == null) return ModelView.redirect("/patients");
        ModelView view = new ModelView("/WEB-INF/views/consultation-detail");
        view.addObject("details", details);
        return view;
    }

    @UrlMapping("/patients/consultations/data")
    @Authentification @Role("medecin")
    public ApiResponse listForPatient(Long id) {
        return ApiResponse.ok(id == null || patients.findById(id) == null ? null : consultations.forPatient(id).stream()
                .map(c -> Map.of("id", c.id(), "dateHeure", c.dateHeure().toString(),
                        "medecin", c.medecinNom(), "etablissement", c.etablissementNom())).toList());
    }

    @UrlMapping("/patients/consultations/detail-data")
    @Authentification @Role("medecin")
    public ApiResponse detailData(Long id) { return ApiResponse.ok(detailsPayload(id)); }

    @UrlMapping("/api/consultations/detail")
    public ApiResponse getConsultationDetails(Long id) { return ApiResponse.ok(detailsPayload(id)); }

    private Map<String, Object> detailsPayload(Long id) {
        ConsultationDetails details = id == null ? null : consultations.findById(id);
        if (details == null) return null;
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("id", details.consultation().id());
        payload.put("patientId", details.consultation().patientId());
        payload.put("patientNom", details.consultation().patientNom());
        payload.put("medecin", details.consultation().medecinNom());
        payload.put("etablissement", details.consultation().etablissementNom());
        payload.put("dateHeure", details.consultation().dateHeure().toString());
        payload.put("parametres", details.parametres().stream().map(p -> Map.of("libelle", p.libelle(),
                "unite", p.unite(), "valeur", p.valeur())).toList());
        payload.put("ordonnance", details.lignes().stream().map(l -> Map.of("medicament", l.medicament(),
                "posologie", l.posologie(), "nbJours", l.nbJours())).toList());
        return payload;
    }

    private ModelView form(Long patientId, String error) {
        ModelView view = new ModelView("/WEB-INF/views/consultation-form");
        view.addObject("patients", patients.getAllPatients());
        view.addObject("parametres", catalogues.parametres());
        view.addObject("etablissements", catalogues.etablissements());
        view.addObject("medicaments", medicaments.all());
        view.addObject("patientId", patientId);
        view.addObject("error", error);
        return view;
    }
}
