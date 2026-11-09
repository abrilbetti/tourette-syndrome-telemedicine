package org.tourette.doctor.ui.controller;

import org.tourette.doctor.ui.view.AppFrame;
import org.tourette.doctor.ui.DoctorActions;

import javax.swing.*;

// TODO SEE WHAT THIS SHOULD DO

public class DoctorController implements DoctorActions {
    private AppFrame appFrame;

    public void setAppFrame(AppFrame appFrame) {
        this.appFrame = appFrame;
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
    public void showRegistrationPersonalInfoScreen(){
        if (appFrame != null) {
            appFrame.showScreen("REGISTRATION_PERSONAL");
        }
    }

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
    public void updatePassword(String username){
        if (appFrame != null) {
            appFrame.showScreen("UPDATE_PASSWORD");
        }
    }
}
