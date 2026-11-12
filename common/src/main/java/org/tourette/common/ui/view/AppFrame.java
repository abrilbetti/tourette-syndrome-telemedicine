package org.tourette.common.ui.view;

import org.tourette.common.ui.CommonActions;

import javax.swing.*;
import java.awt.*;

public class AppFrame extends JFrame{
    private CardLayout layout;
    private JPanel containerPanel;

    private CommonActions commonActions;

    public AppFrame(CommonActions commonActions) {
        this.commonActions = commonActions;

        setTitle("TicTrack: Tourette Syndrome Telemonitoring Application");
        setSize(1100, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // center on the screen

        layout = new CardLayout();
        containerPanel = new JPanel(layout);

        // We add the login panel as a "card"
        LoginPanel loginPanel = new LoginPanel(commonActions);
        containerPanel.add(loginPanel, "LOGIN");

        // We add the RegistrationAccountPanel as a "card"
        RegistrationAccountPanel registrationAccountPanel = new RegistrationAccountPanel(commonActions);
        containerPanel.add(registrationAccountPanel, "REGISTRATION_ACCOUNT");

        // We add the DoctorRegistrationPersonalInfoPanel as a "card"
        DoctorRegistrationPersonalInfoPanel doctorPersonalRegistrationPanel = new DoctorRegistrationPersonalInfoPanel(commonActions);
        containerPanel.add(doctorPersonalRegistrationPanel, "REGISTRATION_PERSONAL_DOCTOR");

        // We add the PatientRegistrationPersonalInfoPanel as a "card"
        PatientRegistrationPersonalInfoPanel patientPersonalRegistrationPanel = new PatientRegistrationPersonalInfoPanel(commonActions);
        containerPanel.add(patientPersonalRegistrationPanel, "REGISTRATION_PERSONAL_PATIENT");

        // We add the UpdatePasswordPanel as a "card"
        PasswordUpdatePanel passwordUpdatePanel = new PasswordUpdatePanel(commonActions);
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
