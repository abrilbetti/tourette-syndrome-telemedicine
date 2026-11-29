package server.ui.view;

import server.ui.controller.AdminController;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

/**
 * Main window of the server administrator.
 * <p>
 * Closing the window would also stop the server, so the X does not close it directly: it asks the controller,
 * which asks for the administrator password (and a confirmation if patients are connected).
 */
public class AppFrame extends JFrame {

    private final CardLayout layout = new CardLayout();
    private final JPanel containerPanel = new JPanel(layout);

    /**
     * @param adminController controller that decides what happens when the window is closed
     */
    public AppFrame(AdminController adminController) {
        setTitle("TicTrack Server - Admin Portal");
        setSize(1100, 700);
        setMinimumSize(new Dimension(950, 620));
        setLocationRelativeTo(null); // center on the screen

        // The X does nothing by itself: the controller checks the password before stopping the server
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                adminController.requestExit();
            }
        });

        try {
            setIconImage(new ImageIcon(getClass().getResource("/TicTrack_Logo.png")).getImage());
        } catch (Exception e) {
            // Without the logo the window just uses the default Java icon
        }

        add(containerPanel);
    }

    /** Shows the card with that name */
    public void showScreen(String screenName) {
        layout.show(containerPanel, screenName);
    }

    /** Adds a screen to the window */
    public void addCard(JPanel panel, String cardName) {
        containerPanel.add(panel, cardName);
    }

    /** Removes a screen (used to replace the login screen with a new, empty one) */
    public void removeCard(JPanel panel) {
        containerPanel.remove(panel);
    }
}