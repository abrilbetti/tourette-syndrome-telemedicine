package org.tourette.doctor.model;

import org.tourette.common.model.Gender;
import org.tourette.common.model.DoctorSpecialty;

public class Doctor {
    private final int doctorId;
    private String name;
    private String surname;
    private String email;
    private DoctorSpecialty doctorSpecialty;
    private Gender gender;
    private static int numDoctors; // this variable is used for generating the autoincrement unique doctor ID


    public Doctor(String name, String surname, String email, DoctorSpecialty doctorSpecialty, Gender gender) {
        this.doctorId = generateDoctorID();
        this.name = name;
        this.surname = surname;
        this.email = email;
        this.doctorSpecialty = doctorSpecialty;
        this.gender = gender;
    }

    public int getDoctorId() {
        return doctorId;
    }

    /**
     * Method that generates a unique doctor ID for each doctor. It does it increasingly.
     * @return the generated doctor ID.
     */
    private static int generateDoctorID(){
        numDoctors++;
        return numDoctors;
    }
}
