package mg.sante.service;

import java.sql.Connection;
import java.util.List;
import junit.framework.TestCase;
import mg.sante.db.Database;
import mg.sante.dto.ConsultationFormDto;
import mg.sante.model.ConsultationDetails;
import mg.sante.repository.ConsultationRepository;
import mg.sante.repository.MedicamentRepository;

public class ConsultationServiceTest extends TestCase {
    @Override protected void setUp() {
        System.setProperty("sante.db.url", "jdbc:h2:mem:sprint4_" + System.nanoTime() + ";DB_CLOSE_DELAY=-1");
        Database.initialize(true);
    }
    @Override protected void tearDown() { System.clearProperty("sante.db.url"); }

    public void testCreatesCompleteConsultationAndRollsBackInvalidMedicine() throws Exception {
        long patientId = new PatientService().getAllPatients().get(0).getId();
        MedicamentRepository medicines = new MedicamentRepository();
        long medicineId = medicines.create("Traitement test");
        ConsultationFormDto form = form(patientId);
        ConsultationService service = new ConsultationService();
        long id = service.create(form, "medecin@demo.local",
                List.of(new ConsultationService.Ligne(medicineId, "Selon ordonnance test", 3)));
        ConsultationRepository repository = new ConsultationRepository();
        ConsultationDetails details = repository.findById(id);
        assertNotNull(details);
        assertEquals(patientId, details.consultation().patientId());
        assertEquals("Medecin Demo", details.consultation().medecinNom());
        assertEquals("Clinique de demonstration", details.consultation().etablissementNom());
        assertEquals(5, details.parametres().size());
        assertEquals(1, details.lignes().size());
        assertEquals(medicineId, details.lignes().get(0).medicamentId());
        assertEquals(1, repository.forPatient(patientId).size());
        try {
            service.create(form, "medecin@demo.local",
                    List.of(new ConsultationService.Ligne(999999, "Erreur test", 2)));
            fail("Medicament inconnu accepte");
        } catch (IllegalArgumentException expected) { assertEquals("Medicament inconnu", expected.getMessage()); }
        assertEquals(1, repository.forPatient(patientId).size());
        try (Connection connection = Database.open(); var rows = connection.createStatement()
                .executeQuery("SELECT COUNT(*) FROM consultation_mere")) {
            rows.next();
            assertEquals(1, rows.getInt(1));
        }
    }

    public void testMedicationCannotBeDeletedWhilePrescribed() {
        long patientId = new PatientService().getAllPatients().get(0).getId();
        MedicamentRepository medicines = new MedicamentRepository();
        long medicineId = medicines.create("Traitement suivi");
        new ConsultationService().create(form(patientId), "medecin@demo.local",
                List.of(new ConsultationService.Ligne(medicineId, "Selon ordonnance test", 4)));
        try { medicines.delete(medicineId); fail("Suppression acceptee"); }
        catch (IllegalArgumentException expected) { assertNotNull(medicines.findById(medicineId)); }
    }

    private ConsultationFormDto form(long patientId) {
        ConsultationFormDto form = new ConsultationFormDto();
        form.setPatientId(patientId);
        form.setEtablissementId(1L);
        form.setPulse(72.0);
        form.setTemperature(37.0);
        form.setTensionSystolique(120.0);
        form.setTensionDiastolique(80.0);
        form.setPoids(65.0);
        return form;
    }
}
