package org.tourette.common.ui.view;

import org.tourette.common.ui.CommonActions;
import org.tourette.common.ui.LoginActions;

import javax.swing.*;
import java.awt.*;

public class AppFrame extends JFrame{
    private CardLayout layout;
    private JPanel containerPanel;

    private LoginActions loginActions;

    public AppFrame(LoginActions loginActions) {
        this.loginActions = loginActions;

        setTitle("TicTrack: Tourette Syndrome Telemonitoring Application");
        setSize(1100, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // center on the screen

        layout = new CardLayout();
        containerPanel = new JPanel(layout);

        // We add the login panel as a "card"
        LoginPanel loginPanel = new LoginPanel(loginActions);
        containerPanel.add(loginPanel, "LOGIN");

        // We redirect to the registration panels only if the client logging in is not a user.
        if(loginActions instanceof CommonActions commonActions) {
            // We add the RegistrationAccountPanel as a "card"
            RegistrationAccountPanel registrationAccountPanel = new RegistrationAccountPanel(commonActions);
            containerPanel.add(registrationAccountPanel, "REGISTRATION_ACCOUNT");

            // We add the DoctorRegistrationPersonalInfoPanel as a "card"
            DoctorRegistrationPersonalInfoPanel doctorPersonalRegistrationPanel = new DoctorRegistrationPersonalInfoPanel(commonActions);
            containerPanel.add(doctorPersonalRegistrationPanel, "REGISTRATION_PERSONAL_DOCTOR");

            // We add the PatientRegistrationPersonalInfoPanel as a "card"
            PatientRegistrationPersonalInfoPanel patientPersonalRegistrationPanel = new PatientRegistrationPersonalInfoPanel(commonActions);
            containerPanel.add(patientPersonalRegistrationPanel, "REGISTRATION_PERSONAL_PATIENT");
        }
        // We add the UpdatePasswordPanel as a "card"
        PasswordUpdatePanel passwordUpdatePanel = new PasswordUpdatePanel(loginActions);
        containerPanel.add(passwordUpdatePanel, "UPDATE_PASSWORD");

        // We add the container to the frame
        add(containerPanel);

        // Show the login screen by default
        layout.show(containerPanel, "LOGIN");
    }

    // Method to switch screens later when needed (part of Navigator pattern)
    public void showScreen(String screenName) {
        layout.show(containerPanel, screenName);
    }

    // We add manually the addCard method since the helper method did not work when calling it
    public void addCard(JPanel panel, String cardName) {
        containerPanel.add(panel, cardName);
    }
}
