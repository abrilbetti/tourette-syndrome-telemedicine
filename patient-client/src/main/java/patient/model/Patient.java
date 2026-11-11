package patient.model;

import org.tourette.common.model.Gender;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * This class stores the personal information of a patient and its monitoring sessions.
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
    private final List<MonitoringSession> monitoringSessionList; // parametric polymorphism; final because the reference to the List will never change

    /**
     * Fully parametrized constructor.
     * @param patientId unique identifier of the patient
     * @param assignedDoctorId identification of the assigned doctor. It can be mutable
     * @param name patient's name
     * @param surname patient's surname
     * @param email patient's email address
     * @param dateOfBirth patient's date of birth in format DD-MM-YY
     * @param phoneNumber patient's phone number
     * @param gender patient's sex
     * @param monitoringSessionList list of the monitoring sessions of a patient
     */
    public Patient(int patientId, int assignedDoctorId, String name, String surname, String email, LocalDate dateOfBirth,
                   String phoneNumber, Gender gender, List<MonitoringSession> monitoringSessionList) {
        this.patientId = patientId;
        this.assignedDoctorId = assignedDoctorId;
        this.name = name;
        this.surname = surname;
        this.email = email;
        this.dateOfBirth = dateOfBirth;
        this.phoneNumber = phoneNumber;
        this.gender = gender;
        this.monitoringSessionList = monitoringSessionList;
        // TODO VERIFY THAT THE DATE OF BIRTH IS INTRODUCED IN THE CORRECT FORMAT
        // TODO VERIFY THAT THE PHONE NUMBER FULFILLS THE STANDARD FORMAT
    }

    /**
     * Constructor that initializes an empty list of monitoring sessions.
     * @param patientId unique identifier of the patient
     * @param assignedDoctorId identification of the assigned doctor. It can be mutable
     * @param name patient's name
     * @param surname patient's surname
     * @param email patient's email address
     * @param dateOfBirth patient's date of birth in format DD-MM-YY
     * @param phoneNumber patient's phone number
     * @param gender patient's sex
     */
    public Patient(int patientId, int assignedDoctorId, String name, String surname, String email, LocalDate dateOfBirth,
                   String phoneNumber, Gender gender) {
        this(patientId, assignedDoctorId, name, surname, email, dateOfBirth, phoneNumber, gender, new ArrayList<>());

    }

    public int getPatientId() {
        return patientId;
    }

    public int getAssignedDoctorId() {
        return assignedDoctorId;
    }


}
