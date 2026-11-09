package org.tourette.doctor.ui.view;

import org.tourette.doctor.ui.DoctorActions;

import javax.swing.*;
import java.awt.*;

/**
 * This class serves as our main container window (JFrame) that will hold your screens using CardLayout.
 */
public class AppFrame extends JFrame {
    private CardLayout layout;
    private JPanel containerPanel;

    private DoctorActions doctorActions;

    public AppFrame(DoctorActions doctorActions) {
        this.doctorActions = doctorActions;

        setTitle("TicTrack: Tourette Syndrome Telemonitoring Application");
        setSize(700, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // center on the screen

        layout = new CardLayout();
        containerPanel = new JPanel(layout);

        // We add the login panel as a "card"
        LoginPanel loginPanel = new LoginPanel(doctorActions);
        containerPanel.add(loginPanel, "LOGIN");

        // We add the RegistrationAccountPanel as a "card"
        RegistrationAccountPanel registrationAccountPanel = new RegistrationAccountPanel(doctorActions);
        containerPanel.add(registrationAccountPanel, "REGISTRATION_ACCOUNT");

        // We add the  RegistrationPersonalInfoPanel as a "card"
        RegistrationPersonalInfoPanel registrationPersonalInfoPanel = new RegistrationPersonalInfoPanel(doctorActions);
        containerPanel.add(registrationPersonalInfoPanel, "REGISTRATION_PERSONAL");

        // We add the UpdatePasswordPanel as a "card"
        PasswordUpdatePanel passwordUpdatePanel = new PasswordUpdatePanel(doctorActions);
        containerPanel.add(passwordUpdatePanel, "UPDATE_PASSWORD");


        // We add the container to the frame
        add(containerPanel);

        // Show the login screen by default
        layout.show(containerPanel, "LOGIN");
    }

    // TODO
    // Method to switch screens later when needed (part of Navigator pattern)
    public void showScreen(String screenName) {
        layout.show(containerPanel, screenName);
    }
}
