package org.tourette.server.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.tourette.common.exceptions.InvalidInputException;
import org.tourette.common.exceptions.NotFoundException;
import org.tourette.common.exceptions.TelemedicineException;
import org.tourette.common.model.enums.AccountStatus;
import org.tourette.common.model.Doctor;
import org.tourette.common.model.enums.DoctorSpecialty;
import org.tourette.common.model.enums.Gender;
import org.tourette.common.model.PatientProfile;
import org.tourette.server.ServerServices;
import org.tourette.server.no.db.Database;
import org.tourette.server.no.db.UserDataAccessObject;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Tests of the patient's profile and doctor choice against a real SQLite file in a temporary folder.
 * Never delete tests
 */
class PatientServiceTest {

    @TempDir
    Path tempFolder;

    private ServerServices services;
    private UserDataAccessObject userDao;
    private int anaId;
    private int martaId;   // approved doctor
    private int pendingId; // doctor not approved yet

    @BeforeEach
    void createDatabaseWithOnePatientAndTwoDoctors() throws TelemedicineException {
        Database database = new Database(tempFolder.resolve("test.db"));
        services = ServerServices.create(database);
        userDao = new UserDataAccessObject(database);

        anaId = services.authentication().registerPatient("ana", "secret123", "Ana", "Garcia", "FEMALE",
                "ana@example.com", "600 123 456", "2004-03-15");
        martaId = services.authentication().registerDoctor("drlopez", "secret123", "Marta", "Lopez",
                "marta@example.com", "NEUROLOGY", "FEMALE");
        pendingId = services.authentication().registerDoctor("drnew", "secret123", "Pablo", "Nuevo",
                "pablo@example.com", "PEDIATRICS", "MALE");
        userDao.approveDoctor("drlopez"); // only Marta is approved
    }

    @Test
    void profileHasTheRegisteredDataAndNoDoctor() throws TelemedicineException {
        PatientProfile profile = services.patients().getProfile(anaId);

        assertEquals("Ana", profile.name());
        assertEquals(Gender.FEMALE, profile.gender());
        assertEquals("600 123 456", profile.phone());
        assertEquals(LocalDate.of(2004, 3, 15), profile.dateOfBirth());
        assertFalse(profile.hasDoctor());
    }

    @Test
    void profileCanBeUpdatedAndOptionalFieldsEmptied() throws TelemedicineException {
        services.patients().updateProfile(anaId, " Ana Maria ", "Garcia", "ana.maria@example.com", "", "");

        PatientProfile profile = services.patients().getProfile(anaId);
        assertEquals("Ana Maria", profile.name()); // spaces removed
        assertEquals("ana.maria@example.com", profile.email());
        assertNull(profile.phone());
        assertNull(profile.dateOfBirth());
    }

    @Test
    void invalidUpdateIsRejectedAndNothingChanges() throws TelemedicineException {
        assertThrows(InvalidInputException.class,
                () -> services.patients().updateProfile(anaId, "Ana", "Garcia", "not-an-email", "", ""));

        assertEquals("ana@example.com", services.patients().getProfile(anaId).email());
    }

    @Test
    void onlyApprovedDoctorsAreListed() throws TelemedicineException {
        List<Doctor> doctors = services.patients().listAvailableDoctors();

        assertEquals(1, doctors.size());
        assertEquals(martaId, doctors.get(0).getDoctorID());
    }

    @Test
    void patientChoosesADoctorAndGetsItBack() throws TelemedicineException {
        services.patients().assignDoctor(anaId, martaId);

        assertEquals(martaId, services.patients().getProfile(anaId).assignedDoctorId());
        assertEquals("Lopez", services.patients().getAssignedDoctor(anaId).getSurname());
    }

    @Test
    void pendingOrUnknownDoctorsCannotBeChosen() {
        assertThrows(NotFoundException.class, () -> services.patients().assignDoctor(anaId, pendingId));
        assertThrows(NotFoundException.class, () -> services.patients().assignDoctor(anaId, 999));
    }

    @Test
    void askingForTheDoctorBeforeChoosingOneIsNotFound() {
        assertThrows(NotFoundException.class, () -> services.patients().getAssignedDoctor(anaId));
    }

    @Test
    void doctorProfileCanBeRead() throws TelemedicineException {
        assertEquals(DoctorSpecialty.NEUROLOGY, services.doctors().getProfile(martaId).getDoctorSpecialty());
        // a doctor still waiting for approval can read their own profile
        assertEquals(AccountStatus.PENDING_APPROVAL, services.doctors().getProfile(pendingId).getStatus());
    }
}
