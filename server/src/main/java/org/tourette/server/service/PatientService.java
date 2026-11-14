package org.tourette.server.service;

import org.tourette.common.exceptions.InvalidInputException;
import org.tourette.common.exceptions.NotFoundException;
import org.tourette.common.exceptions.StorageException;
import org.tourette.common.model.AccountStatus;
import org.tourette.common.model.Doctor;
import org.tourette.common.model.PatientProfile;
import org.tourette.server.db.DoctorDataAccessObject;
import org.tourette.server.db.PatientDataAccessObject;
import org.tourette.server.security.InputValidator;

import java.time.LocalDate;
import java.util.List;

/**
 * Rules of everything a logged-in patient does with their own data:
 * see and edit the profile, look at the doctors and choose one.
 * <p>
 * Every method receives the id of the logged-in patient from the ClientHandler (never from the
 * message), so a patient can only read or change their OWN data.
 */
public class PatientService {

    private final PatientDataAccessObject patientDao;
    private final DoctorDataAccessObject doctorDao;

    public PatientService(PatientDataAccessObject patientDao, DoctorDataAccessObject doctorDao) {
        this.patientDao = patientDao;
        this.doctorDao = doctorDao;
    }

    /**
     * @throws NotFoundException if the patient does not exist
     * @throws StorageException  if the database fails
     */
    public PatientProfile getProfile(int patientId) throws NotFoundException, StorageException {
        return patientDao.findById(patientId).orElseThrow(() -> new NotFoundException("Patient", patientId));
    }

    /**
     * Validates and saves the editable data (gender and username cannot be changed).
     * @param phone       optional: may be empty
     * @param dateOfBirth optional: empty, or yyyy-MM-dd
     * @return the profile as it is now stored
     * @throws InvalidInputException if a field is not valid
     * @throws NotFoundException     if the patient does not exist
     * @throws StorageException      if the database fails
     */
    public PatientProfile updateProfile(int patientId, String name, String surname, String email, String phone,
                                        String dateOfBirth)
            throws InvalidInputException, NotFoundException, StorageException {
        String cleanName = InputValidator.checkName("name", name);
        String cleanSurname = InputValidator.checkName("surname", surname);
        String cleanEmail = InputValidator.checkEmail(email);
        String cleanPhone = InputValidator.checkOptionalPhone(phone);
        LocalDate birthDate = InputValidator.parseOptionalBirthDate(dateOfBirth);
        if (!patientDao.update(patientId, cleanName, cleanSurname, cleanEmail, cleanPhone, birthDate)) {
            throw new NotFoundException("Patient", patientId);
        }
        return getProfile(patientId);
    }

    /** @return the doctors a patient can choose (only approved ones) */
    public List<Doctor> listAvailableDoctors() throws StorageException {
        return doctorDao.findApproved();
    }

    /**
     * @throws NotFoundException if the doctor does not exist or is not approved yet
     * @throws StorageException  if the database fails
     */
    public void assignDoctor(int patientId, int doctorId) throws NotFoundException, StorageException {
        Doctor doctor = doctorDao.findById(doctorId).orElseThrow(() -> new NotFoundException("Doctor", doctorId));
        if (doctor.getStatus() != AccountStatus.APPROVED) {
            // Same message as "does not exist": patients must not learn about pending accounts
            throw new NotFoundException("Doctor", doctorId);
        }
        if (!patientDao.setAssignedDoctor(patientId, doctorId)) {
            throw new NotFoundException("Patient", patientId);
        }
    }

    /**
     * @return the doctor chosen by the patient
     * @throws NotFoundException if the patient has not chosen a doctor yet
     * @throws StorageException  if the database fails
     */
    public Doctor getAssignedDoctor(int patientId) throws NotFoundException, StorageException {
        PatientProfile profile = getProfile(patientId);
        if (!profile.hasDoctor()) {
            throw new NotFoundException("You have not chosen a doctor yet");
        }
        return doctorDao.findById(profile.assignedDoctorId())
                .orElseThrow(() -> new NotFoundException("Doctor", profile.assignedDoctorId()));
    }
}
