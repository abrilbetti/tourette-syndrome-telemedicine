package org.tourette.common.model;

import org.tourette.common.exceptions.InvalidInputException;
import org.tourette.common.model.enums.Gender;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * This class stores the personal information of a patient and its monitoring sessions.
 */
public class Patient {
    // TODO SEE WHAT DO WE DO WITH DOCTOR ID
    private final int patientID;
    private int assignedDoctorID; // Not final to enable a patient to change its doctor
    private String name;
    private String surname;
    private String email;
    private LocalDate dateOfBirth;
    private String phoneNumber;
    private Gender gender;
    private final List<MonitoringSession> monitoringSessionList; // parametric polymorphism; final because the reference to the List will never change
    private static int numPatients; // this variable is used for generating the autoincrement unique doctor ID


    /**
     * Fully parametrized constructor.
     * @param patientID unique identifier of the patient
     * @param assignedDoctorID identification of the assigned doctor. It can be mutable
     * @param name patient's name
     * @param surname patient's surname
     * @param email patient's email address
     * @param dateOfBirth patient's date of birth in format DD-MM-YY
     * @param phoneNumber patient's phone number
     * @param gender patient's sex
     * @param monitoringSessionList list of the monitoring sessions of a patient
     */
    public Patient(int patientID, int assignedDoctorID, String name, String surname, String email, LocalDate dateOfBirth,
                   String phoneNumber, Gender gender, List<MonitoringSession> monitoringSessionList) throws InvalidInputException {
        if(!isDateValid(dateOfBirth)){
            throw new InvalidInputException("Invalid date of birth", "must be past and from 1906 onwards");
        }
        if(!isPhoneNumberValid(phoneNumber)){
            throw new InvalidInputException("Invalid phone number", "must be 15 digits or less");
            // TODO ADD JOptionPanel messages in the RegisterPanel so that if the user introduces an invalid dob, it is asked to re-introduce it !!!
            // TODO DO THE SAME FOR EACH POLEMIC ATTRIBUTE BOTH IN PATIENT AND DOCTOR
        }

        this.patientID = patientID; // TODO I THINK HERE WE SHOULD CALL THE METHOD THAT AUTOMATICALLY GENERATES AN INCREASING ID
        // this.patientID = generatePatientID(); // i.e. THE CONSTRUCTOR SHOULD NOT RECEIVE THE PATIENTID
        // this.assignedDoctorID = assignedDoctorID;
        this.assignedDoctorID = -1; // I set the doctor ID to -1 which means that the patient has not chosen a doctor yet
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
     * @param patientID unique identifier of the patient
     * @param assignedDoctorID identification of the assigned doctor. It can be mutable
     * @param name patient's name
     * @param surname patient's surname
     * @param email patient's email address
     * @param dateOfBirth patient's date of birth in format DD-MM-YY
     * @param phoneNumber patient's phone number
     * @param gender patient's sex
     */
    public Patient(int patientID, int assignedDoctorID, String name, String surname, String email, LocalDate dateOfBirth,
                   String phoneNumber, Gender gender) throws InvalidInputException {
        // TODO I THINK HERE WE SHOULD CALL THE METHOD THAT AUTOMATICALLY GENERATES AN INCREASING ID
        // this.patientID = generatePatientID(); // i.e. THE CONSTRUCTOR SHOULD NOT RECEIVE THE PATIENTID

        this(patientID, assignedDoctorID, name, surname, email, dateOfBirth, phoneNumber, gender, new ArrayList<>());

    }

    /**
     * This constructor was built with the purpose of creating a patient instance with their information that we consider to be
     * relevant for the "My account" panel of the Patient's main panel.
     * @param patientID the ID of the patient
     * @param name name of the patient
     * @param surname surname of the patient
     * @param email the email of the patient
     * @param dateOfBirth the dob of the patient
     * @param phoneNumber the patient's phone number
     * @param gender the gender of the patient
     */
    public Patient(int patientID, String name, String surname, String email, LocalDate dateOfBirth, String phoneNumber, Gender gender) {
        this.patientID = patientID;
        // here we do have patientID in the constructor because this is the patient's information that is retrieved from the DB --> it already has an ID generated and stored in the DB
        this.assignedDoctorID = -1; // -1 means that the patient has not chosen a doctor yet
        this.name = name;
        this.surname = surname;
        this.email = email;
        this.dateOfBirth = dateOfBirth;
        this.phoneNumber = phoneNumber;
        this.gender = gender;
        this.monitoringSessionList = new ArrayList<>();
    }


    /**
     * Method that generates a unique patient ID for each patient. It does it increasingly.
     * @return the generated patient ID.
     */
    private static int generatePatientID(){
        numPatients++;
        return numPatients;
    }

    /**
     * Method that checks whether the birthdate introduced by the user is valid (a past or the current date)
     * @param birthDate date introduced by the user
     * @return true if the date is valid and false if it is not
     */
    private boolean isDateValid(LocalDate birthDate){
        LocalDate now = LocalDate.now();
        //If the birthday is in the future or if the year is smaller than 1906 it is not valid and a false will be returned.
        if (!birthDate.isAfter(now) || birthDate.getYear() < 1906 || birthDate.getDayOfMonth() < 1  || birthDate.getDayOfMonth() > 31
                || birthDate.getMonthValue() <1 || birthDate.getMonthValue() > 12) {
            return false;
        }
        return true;
    }

    /**
     * Method that checks whether the phone number introduced by the user is valid
     * @param phoneNumber phone number introduced by the user
     * @return true if the phone number is valid and false if it is not
     */
    private boolean isPhoneNumberValid(String phoneNumber){
        int digitLimit = 15;
        //If the phone number is larger than 15 digits or if introduced digits are not all numbers.
        if (phoneNumber.length() > 15 || phoneNumber.chars().allMatch(Character::isDigit)){
            return false;
        }
        return true;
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

    public List<MonitoringSession> getMonitoringSessionList() {
        return monitoringSessionList;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setSurname(String surname) {
        this.surname = surname;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setDateOfBirth(LocalDate dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public void setGender(Gender gender) {
        this.gender = gender;
    }

    public void setAssignedDoctorID(int assignedDoctorID) {
        this.assignedDoctorID = assignedDoctorID;
    }

}
