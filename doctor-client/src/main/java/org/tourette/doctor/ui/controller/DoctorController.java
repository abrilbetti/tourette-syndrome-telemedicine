package org.tourette.doctor.ui.controller;

import org.tourette.common.model.Doctor;
import org.tourette.common.model.Patient;
import org.tourette.common.model.User;
import org.tourette.common.model.enums.Role;
import org.tourette.doctor.ui.DoctorActions;
import org.tourette.common.ui.view.AppFrame;
//import patient.ui.view.PatientRegistrationPersonalInfoPanel;


import javax.swing.*;

public class DoctorController implements DoctorActions {
    private AppFrame appFrame;
    private String tempUsername; // This variables will store the username and password of the Client we are registering
    private String tempPassword;

    public void setAppFrame(AppFrame appFrame) {
        this.appFrame = appFrame;

//        DoctorRegistrationPersonalInfoPanel regDoctorPersonalPanel = new DoctorRegistrationPersonalInfoPanel(this);
//        appFrame.addCard(regDoctorPersonalPanel, "DOCTOR_REGISTRATION_PERSONAL");
        /*
        PatientRegistrationPersonalInfoPanel regPatientPersonalPanel = new PatientRegistrationPersonalInfoPanel(this);
        appFrame.addCard(regPatientPersonalPanel, "PATIENT_REGISTRATION_PERSONAL");
        */
    }

    @Override
    public void login(String username, String password) {
        // Temporary feedback for testing purposes
        // Later, this is where you will call your ServerConnection!
        System.out.println("Attempting login for: " + username);
        JOptionPane.showMessageDialog(appFrame,
            "Login clicked for user: " + username + "\n(Network implementation pending)",
            "Info",
            JOptionPane.INFORMATION_MESSAGE);
    }

    @Override
    public void showLoginScreen(){
        if (appFrame != null) {
            appFrame.showScreen("LOGIN");
        }
    }

    @Override
    public void showRegistrationAccountScreen(){
        if (appFrame != null) {
            appFrame.showScreen("REGISTRATION_ACCOUNT");
        }
    }

    @Override
    public void showPasswordUpdateScreen(String username, String newPassword){
        if (appFrame != null) {
            appFrame.showScreen("UPDATE_PASSWORD");
        }
        // TODO complete with BACKEND --> call the function of the server connection that updates the doctor's password
    }

    @Override
    public void registerUser(User user) {
        if (user.getRole() == Role.DOCTOR) {
            appFrame.showScreen("REGISTRATION_PERSONAL_DOCTOR");
        } else {
            appFrame.showScreen("REGISTRATION_PERSONAL_PATIENT");
        }
    }

    @Override
    public void registerDoctor(Doctor doctor) {

    }

    @Override
    public void registerDoctor(String name, String surname, String email, String specialty, String gender) {
        System.out.println("Registering Doctor: " + name + " " + surname + " (" + tempUsername + ")");
        JOptionPane.showMessageDialog(appFrame, "Doctor account created successfully!");
        showLoginScreen();
    }

    @Override
    public void registerPatient(Patient patient) {
        System.out.println("Registering Patient from Doctor Portal: " + patient.getName() + " " + patient.getSurname());
        JOptionPane.showMessageDialog(appFrame, "Patient account created successfully!");
        showLoginScreen();
    }
}
