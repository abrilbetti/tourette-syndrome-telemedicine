package org.tourette.doctor.model;

import org.tourette.doctor.model.enums.AccountStatus;
import org.tourette.doctor.model.enums.DoctorSpecialty;
import org.tourette.doctor.model.enums.Gender;

/**
 * The doctor that uses the doctor application. The server sends it after a correct DOCTOR_LOGIN.
 * <p>
 * The field names are exactly the same as in the server's Doctor class, because Gson converts JSON to objects by
 * matching the field names.
 */
public class Doctor {

    private final int doctorID; // the same number as the user ID of the account
    private final String name;
    private final String surname;
    private final String email;
    private final DoctorSpecialty doctorSpecialty;
    private final Gender gender;
    private final AccountStatus status;

    /**
     * @param doctorID        ID of the doctor (given by the server)
     * @param name            name of the doctor
     * @param surname         surname of the doctor
     * @param email           email of the doctor
     * @param doctorSpecialty specialty of the doctor
     * @param gender          gender of the doctor
     * @param status          APPROVED for a doctor that can log in
     */
    public Doctor(int doctorID, String name, String surname, String email, DoctorSpecialty doctorSpecialty,
                  Gender gender, AccountStatus status) {
        this.doctorID = doctorID;
        this.name = name;
        this.surname = surname;
        this.email = email;
        this.doctorSpecialty = doctorSpecialty;
        this.gender = gender;
        this.status = status;
    }

    public int getDoctorID() {
        return doctorID;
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

    public DoctorSpecialty getDoctorSpecialty() {
        return doctorSpecialty;
    }

    public Gender getGender() {
        return gender;
    }

    public AccountStatus getStatus() {
        return status;
    }

    /** @return "Dr. Name Surname", used in the title of the dashboard */
    public String getDisplayName() {
        return "Dr. " + name + " " + surname;
    }
}
