package org.tourette.doctor.ui.view;

import org.tourette.doctor.ui.DoctorActions;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

/**
 * Main window of the doctor application. It shows one screen at a time with a CardLayout (login, registration
 * step 1 and 2, dashboard). The controller decides which screen is shown (Navigator pattern).
 */
public class AppFrame extends JFrame {

    private final CardLayout layout = new CardLayout();
    private final JPanel containerPanel = new JPanel(layout);

    /**
     * @param doctorActions the controller: closing the window asks it to close the connection first
     */
    public AppFrame(DoctorActions doctorActions) {
        setTitle("TicTrack: Doctor Application");
        setSize(1100, 700);
        setMinimumSize(new Dimension(950, 620));
        setLocationRelativeTo(null); // center on the screen

        // the close button (X) does not kill the application at once: the controller closes the connection first
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                doctorActions.exitApplication();
            }
        });

        add(containerPanel);
    }

    /** Shows one screen by its name */
    public void showScreen(String screenName) {
        layout.show(containerPanel, screenName);
    }

    /** Adds a screen with a name */
    public void addCard(JPanel panel, String cardName) {
        containerPanel.add(panel, cardName);
    }

    /** Removes a screen (the dashboard is removed at logout, so the next doctor never sees old data) */
    public void removeCard(JPanel panel) {
        containerPanel.remove(panel);
        containerPanel.revalidate();
        containerPanel.repaint();
    }
}
