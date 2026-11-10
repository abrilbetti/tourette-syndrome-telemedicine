package org.tourette.doctor.ui.controller;

import org.tourette.common.model.Role;
import org.tourette.doctor.ui.DoctorActions;
import org.tourette.common.ui.view.AppFrame;
import org.tourette.doctor.ui.view.RegistrationPersonalInfoPanel;

import javax.swing.*;

public class DoctorController implements DoctorActions {
    private AppFrame appFrame;

    public void setAppFrame(AppFrame appFrame) {
        this.appFrame = appFrame;

        RegistrationPersonalInfoPanel regPersonalPanel = new RegistrationPersonalInfoPanel(this);
        appFrame.addCard(regPersonalPanel, "REGISTRATION_PERSONAL");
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

//    @Override
//    public void showRegistrationPersonalInfoScreen(){
//        if (appFrame != null) {
//            appFrame.showScreen("REGISTRATION_PERSONAL");
//        }
//    }

    @Override
    public void showRegistrationAccountScreen(){
        if (appFrame != null) {
            appFrame.showScreen("REGISTRATION_ACCOUNT");
        }
    }

    @Override
    public void registerDoctor(String name, String surname, String specialty, String gender){
        // TODO HANDLE REGISTRATION LOGIC IN THE BACKEND
    }

    @Override
    public void showPasswordUpdateScreen(String username, String newPassword){
        if (appFrame != null) {
            appFrame.showScreen("UPDATE_PASSWORD");
        }
        // TODO complete with BACKEND --> call the function of the server connection that updates the doctor's password
    }

    @Override
    public void handleRegistrationStep1(String username, String password, Role role) {
        if (role == Role.DOCTOR) {
            // TODO: Save username/password temporarily if needed for the final registration step
            appFrame.showScreen("REGISTRATION_PERSONAL");
        } else {
            JOptionPane.showMessageDialog(appFrame,
                    "Please use the Patient portal for patient registrations.",
                    "Invalid Role",
                    JOptionPane.WARNING_MESSAGE);
        }
    }
}
