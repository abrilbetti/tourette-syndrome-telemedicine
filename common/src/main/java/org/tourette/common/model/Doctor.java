package org.tourette.common.model;

import org.tourette.common.model.enums.AccountStatus;
import org.tourette.common.model.enums.DoctorSpecialty;
import org.tourette.common.model.enums.Gender;

public class Doctor {
    private final int doctorID;
    private String name;
    private String surname;
    private String email;
    private DoctorSpecialty doctorSpecialty;
    private Gender gender;
    private static int numDoctors; // this variable is used for generating the autoincrement unique doctor ID
    private AccountStatus status;

// TODO SEE WHAT DO WE DO WITH DOCTOR ID
    public Doctor(String name, String surname, String email, DoctorSpecialty doctorSpecialty, Gender gender) {
        this.doctorID = generateDoctorID();
        this.name = name;
        this.surname = surname;
        this.email = email;
        this.doctorSpecialty = doctorSpecialty;
        this.gender = gender;
        this.status = AccountStatus.PENDING_APPROVAL;
    }

    public Doctor(int doctorID, String name, String surname, String email, DoctorSpecialty doctorSpecialty, Gender gender, AccountStatus status) {
        this.doctorID = doctorID;
        // we receive a doctor ID as parameter because this constructor will be used when we create a Doctor object from a doctor retrieved from the database
        this.name = name;
        this.surname = surname;
        this.email = email;
        this.doctorSpecialty = doctorSpecialty;
        this.gender = gender;
        this.status = status;
    }

    // TODO METHOD OF ADMIN THAT APPROVES THE DOCTOR'S REGISTRATION
    // TODO THIS METHOD WAS CREATED FOR THE DB CONNECTION (DOCTOR MANAGER JDBC) --> BECAUSE ACCOUNT STATUS IS A USER FIELD!!  ( and therefore it cannot be retrieved from doctors)
    public Doctor(int doctorID, String name, String surname, String email, DoctorSpecialty doctorSpecialty, Gender gender) {
        this.doctorID = doctorID;
        // we receive a doctor ID as parameter because this constructor will be used when we create a Doctor object from a doctor retrieved from the database
        this.name = name;
        this.surname = surname;
        this.email = email;
        this.doctorSpecialty = doctorSpecialty;
        this.gender = gender;
    }

    /**
     * Method that generates a unique doctor ID for each doctor. It does it increasingly.
     * @return the generated doctor ID.
     */
    private static int generateDoctorID(){
        numDoctors++;
        return numDoctors;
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

    public void setStatus(AccountStatus status) {
        this.status = status;
    }
}
