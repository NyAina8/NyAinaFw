package mg.sante.service;

import junit.framework.TestCase;
import mg.sante.db.Database;
import mg.sante.controller.PatientController;
import mg.sante.dto.PatientForm;
import mg.sante.model.Utilisateur;
import mg.sante.util.Passwords;

public class SprintOneTest extends TestCase {
    public void testDemoDataIsAvailableAndNotDuplicated() {
        System.setProperty("sante.db.url", "jdbc:h2:mem:sante_demo_test;DB_CLOSE_DELAY=-1");
        try {
            Database.initialize(true);
            Database.initialize(true);
            PatientService patients = new PatientService();
            AuthService auth = new AuthService();
            assertEquals(2, patients.getAllPatients().size());
            assertEquals("medecin", auth.authenticate("medecin@demo.local", "DemoMedecin2026!").getRole());
            assertEquals("patient", auth.authenticate("patient@demo.local", "DemoPatient2026!").getRole());
            assertEquals("patient", auth.authenticate("alice@demo.local", "DemoPatient2026!").getRole());
        } finally {
            System.clearProperty("sante.db.url");
        }
    }

    public void testPatientCrudAndAuthentication() {
        System.setProperty("sante.db.url", "jdbc:h2:mem:sante_test;DB_CLOSE_DELAY=-1");
        try {
            Database.initialize();
            PatientService patients = new PatientService();
            AuthService auth = new AuthService();
            PatientForm form = new PatientForm();
            form.setNom("Aina");
            form.setEmail("Aina@example.com");
            form.setPassword("un-mot-de-passe-tres-long");
            long id = patients.create(form);
            assertEquals(1, patients.getAllPatients().size());
            assertEquals("Aina", patients.findById(id).getNom());
            assertEquals(1, ((java.util.List<?>) new PatientController().getAll().getData()).size());
            assertNotNull(new PatientController().findById(id).getData());
            assertNull(auth.authenticate("aina@example.com", "incorrect"));
            assertFalse(auth.auth("aina@example.com", "incorrect"));
            assertTrue(auth.auth("aina@example.com", "un-mot-de-passe-tres-long"));
            Utilisateur user = auth.authenticate("aina@example.com", "un-mot-de-passe-tres-long");
            assertNotNull(user);
            assertEquals("patient", user.getRole());
            form.setNom("Aina M.");
            form.setPassword("");
            assertTrue(patients.update(id, form));
            assertEquals("Aina M.", patients.findById(id).getNom());
            assertNotNull(auth.authenticate("aina@example.com", "un-mot-de-passe-tres-long"));
            assertTrue(patients.delete(id));
            assertNull(patients.findById(id));
            assertNull(auth.authenticate("aina@example.com", "un-mot-de-passe-tres-long"));
        } finally {
            System.clearProperty("sante.db.url");
        }
    }

    public void testPasswordsUseSalt() {
        String first = Passwords.hash("un-mot-de-passe-tres-long");
        String second = Passwords.hash("un-mot-de-passe-tres-long");
        assertFalse(first.equals(second));
        assertTrue(Passwords.matches("un-mot-de-passe-tres-long", first));
        assertFalse(Passwords.matches("incorrect", first));
    }
}
