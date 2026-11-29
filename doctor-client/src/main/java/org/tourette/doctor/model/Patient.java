package org.tourette.doctor.model;

import org.tourette.doctor.model.enums.Gender;

import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.List;

/**
 * A patient that chose the logged-in doctor, as the server sends it in GET_ASSIGNED_PATIENTS.
 * The doctor application only reads patients: it never creates or changes them.
 * The field names are exactly the same as in the server's Patient class (Gson matches them by name).
 */
public class Patient {

    private final int patientID;
    private final int assignedDoctorID;
    private final String name;
    private final String surname;
    private final String email;
    private final LocalDate dateOfBirth;
    private final String phoneNumber;
    private final Gender gender;
    private final List<MonitoringSession> monitoringSessionList;

    /**
     * Complete constructor (Gson does not need it, but the tests and the views use it).
     */
    public Patient(int patientID, int assignedDoctorID, String name, String surname, String email,
                   LocalDate dateOfBirth, String phoneNumber, Gender gender,
                   List<MonitoringSession> monitoringSessionList) {
        this.patientID = patientID;
        this.assignedDoctorID = assignedDoctorID;
        this.name = name;
        this.surname = surname;
        this.email = email;
        this.dateOfBirth = dateOfBirth;
        this.phoneNumber = phoneNumber;
        this.gender = gender;
        this.monitoringSessionList = monitoringSessionList;
    }

    public int getPatientID() {
        return patientID;
    }

    public int getAssignedDoctorID() {
        return assignedDoctorID;
    }

    public String getName() {
        return name;
    }

    public String getSurname() {
        return surname;
    }

    public String getEmail() {
        return email;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public Gender getGender() {
        return gender;
    }

    /** @return the monitoring sessions of the patient (never null: an empty list if the server sent none) */
    public List<MonitoringSession> getMonitoringSessionList() {
        return monitoringSessionList == null ? new ArrayList<>() : monitoringSessionList;
    }

    /** @return "Name Surname" */
    public String getFullName() {
        return name + " " + surname;
    }

    /** @return age in years today, or -1 if the date of birth is not known */
    public int getAge() {
        if (dateOfBirth == null) {
            return -1;
        }
        return Period.between(dateOfBirth, LocalDate.now()).getYears();
    }

    /** @return how many sessions of this patient have signals and still have no comment of the doctor */
    public int countSessionsWaitingForFeedback() {
        int count = 0;
        for (MonitoringSession session : getMonitoringSessionList()) {
            if (session.isWaitingForFeedback()) {
                count++;
            }
        }
        return count;
    }
}