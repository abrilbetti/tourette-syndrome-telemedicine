package patient.model;

import org.tourette.common.model.Gender;

import java.time.LocalDate;

/**
 * This class stores the personal information of the patient.
 */
public class Patient {
    private final int patientId;
    private int assignedDoctorId; // Not final to enable a patient to change its doctor
    private String name;
    private String surname;
    private String email;
    private LocalDate dateOfBirth;
    private String phoneNumber;
    private Gender gender;

    public Patient(int patientId, int assignedDoctorId, String name, String surname, String email, LocalDate dateOfBirth,
                   String phoneNumber, Gender gender) {
        this.patientId = patientId;
        this.assignedDoctorId = assignedDoctorId;
        this.name = name;
        this.surname = surname;
        this.email = email;
        this.dateOfBirth = dateOfBirth;
        this.phoneNumber = phoneNumber;
        this.gender = gender;
    }

    public int getPatientId() {
        return patientId;
    }

    public int getAssignedDoctorId() {
        return assignedDoctorId;
    }


}
