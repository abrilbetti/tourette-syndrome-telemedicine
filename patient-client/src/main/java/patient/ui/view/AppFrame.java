package patient.ui.view;

import patient.ui.PatientActions;

import javax.swing.*;
import java.awt.*;

/**
 * Contains and displays the different Swing panels using a card layout.
 */
public class AppFrame extends JFrame{
    private CardLayout layout;
    private JPanel containerPanel;

    private PatientActions patientActions;

    public AppFrame(PatientActions patientActions) {
        this.patientActions = patientActions;

        setTitle("TicTrack: Tourette Syndrome Telemonitoring Application");
        setSize(1100, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // center on the screen

        layout = new CardLayout();
        containerPanel = new JPanel(layout);

        // We add the container to the frame
        add(containerPanel);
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
