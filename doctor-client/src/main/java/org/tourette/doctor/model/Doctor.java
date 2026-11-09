package org.tourette.doctor.model;

import org.tourette.common.model.Gender;

public class Doctor {
    final int doctorId;
    String name;
    String surname;
    String email;
    Specialty specialty;
    Gender gender;
    static int numDoctors; // this variable is used for generating the autoincrement unique doctor ID


    public Doctor(String name, String surname, String email, Specialty specialty,Gender gender) {
        this.doctorId = generateDoctorID();
        this.name = name;
        this.surname = surname;
        this.email = email;
        this.specialty = specialty;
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
