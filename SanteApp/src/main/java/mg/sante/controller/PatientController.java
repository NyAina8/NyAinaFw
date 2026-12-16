package mg.sante.controller;

import mg.nyainafw.annotation.Authentification;
import mg.nyainafw.annotation.MyController;
import mg.nyainafw.annotation.Role;
import mg.nyainafw.annotation.UrlMapping;
import mg.nyainafw.mapping.UrlHTTPMethod;
import mg.nyainafw.model.ModelView;
import mg.nyainafw.model.ApiResponse;
import mg.sante.dto.PatientForm;
import mg.sante.model.Utilisateur;
import mg.sante.service.PatientService;
import mg.sante.repository.ConsultationRepository;
import mg.sante.service.MessageHandler;
import jakarta.servlet.http.HttpServletRequest;
import java.util.LinkedHashMap;
import java.util.Map;
import mg.sante.util.QrFiles;
import mg.sante.util.QrUrls;

@MyController
public class PatientController {
    private final PatientService patients = new PatientService();
    private final ConsultationRepository consultations = new ConsultationRepository();

    @UrlMapping("/patients")
    @Authentification
    @Role("medecin")
    public ModelView list() {
        ModelView view = new ModelView("/WEB-INF/views/patients");
        view.addObject("patients", patients.getAllPatients());
        return view;
    }

    @UrlMapping("/patients/detail")
    @Authentification
    @Role("medecin")
    public ModelView detail(Long id, String queueError) {
        Utilisateur patient = id == null ? null : patients.findById(id);
        if (patient == null) return ModelView.redirect("/patients");
        ModelView view = new ModelView("/WEB-INF/views/patient-detail");
        view.addObject("patient", patient);
        view.addObject("qrReady", QrFiles.isReady(patient.getId()));
        view.addObject("qrCdnUrl", QrUrls.imageUrl(System.getenv("SANTE_CDN_BASE_URL"), patient.getId()));
        view.addObject("queueError", queueError);
        return view;
    }

    @UrlMapping("/api/patients")
    public ApiResponse getAll() {
        return ApiResponse.ok(patients.getAllPatients());
    }

    @UrlMapping("/api/patients/detail")
    public ApiResponse findById(Long id) {
        return ApiResponse.ok(patientPayload(id));
    }

    @UrlMapping("/patients/fiche-data")
    @Authentification
    @Role("medecin")
    public ApiResponse ficheData(Long id) { return ApiResponse.ok(patientPayload(id)); }

    private Map<String, Object> patientPayload(Long id) {
        Utilisateur patient = id == null ? null : patients.findById(id);
        if (patient == null) return null;
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("id", patient.getId());
        data.put("nom", patient.getNom());
        data.put("email", patient.getEmail());
        data.put("role", patient.getRole());
        data.put("consultations", consultations.forPatient(patient.getId()).stream().map(c -> Map.of(
                "id", c.id(), "dateHeure", c.dateHeure().toString(),
                "medecin", c.medecinNom(), "etablissement", c.etablissementNom())).toList());
        return data;
    }

    @UrlMapping("/patients/new")
    @Authentification
    @Role("medecin")
    public ModelView newForm() {
        return form(null, null);
    }

    @UrlMapping(value = "/patients/create", httpMethod = UrlHTTPMethod.POST)
    @Authentification
    @Role("medecin")
    public ModelView create(PatientForm patientForm, HttpServletRequest request) {
        try {
            long id = patients.create(patientForm);
            return requestQr(id, request);
        } catch (IllegalArgumentException e) {
            return form(patientForm, e.getMessage());
        }
    }

    @UrlMapping(value = "/patients/qr/request", httpMethod = UrlHTTPMethod.POST)
    @Authentification
    @Role("medecin")
    public ModelView requestQr(Long id, HttpServletRequest request) {
        if (id == null || patients.findById(id) == null) return ModelView.redirect("/patients");
        try {
            MessageHandler handler = (MessageHandler) request.getServletContext().getAttribute(MessageHandler.class.getName());
            handler.sendPatient(id);
            return ModelView.redirect("/patients/detail?id=" + id);
        } catch (RuntimeException e) {
            return ModelView.redirect("/patients/detail?id=" + id + "&queueError=1");
        }
    }

    @UrlMapping("/patients/edit")
    @Authentification
    @Role("medecin")
    public ModelView edit(Long id) {
        Utilisateur patient = id == null ? null : patients.findById(id);
        if (patient == null) return ModelView.redirect("/patients");
        PatientForm form = new PatientForm();
        form.setNom(patient.getNom());
        form.setEmail(patient.getEmail());
        ModelView view = form(form, null);
        view.addObject("id", id);
        return view;
    }

    @UrlMapping(value = "/patients/update", httpMethod = UrlHTTPMethod.POST)
    @Authentification
    @Role("medecin")
    public ModelView update(Long id, PatientForm patientForm) {
        if (id == null) return ModelView.redirect("/patients");
        try {
            if (!patients.update(id, patientForm)) return ModelView.redirect("/patients");
            return ModelView.redirect("/patients/detail?id=" + id);
        } catch (IllegalArgumentException e) {
            ModelView view = form(patientForm, e.getMessage());
            view.addObject("id", id);
            return view;
        }
    }

    @UrlMapping(value = "/patients/delete", httpMethod = UrlHTTPMethod.POST)
    @Authentification
    @Role("medecin")
    public ModelView delete(Long id) {
        if (id != null) patients.delete(id);
        return ModelView.redirect("/patients");
    }

    private ModelView form(PatientForm patient, String error) {
        ModelView view = new ModelView("/WEB-INF/views/patient-form");
        view.addObject("form", patient == null ? new PatientForm() : patient);
        view.addObject("error", error);
        return view;
    }
}
