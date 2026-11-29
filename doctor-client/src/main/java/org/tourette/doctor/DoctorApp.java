package org.tourette.doctor;

import org.tourette.doctor.infrastructure.protocol.DoctorProtocol;
import org.tourette.doctor.ui.controller.DoctorController;
import org.tourette.doctor.ui.view.AppFrame;

import javax.swing.*;

/**
 * Starts the TicTrack doctor application. It is a separate application from the server and the patient
 * application, so it can run on another computer: the doctor writes the address of the server in the login screen.
 * <p>
 * Optional argument: the server address written in the login screen at the start, for example {@code 192.168.1.20}
 * (default: localhost).
 */
public class DoctorApp {

    private static final String DEFAULT_SERVER_ADDRESS = "localhost";

    public static void main(String[] args) {
        String serverAddress = (args.length > 0 && !args[0].isBlank()) ? args[0].trim() : DEFAULT_SERVER_ADDRESS;

        // Rule: always create Swing components on the Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); // the look of the operating system
            } catch (Exception e) {
                // If it fails, Swing uses its default look: the window still works
            }

            // MVC: the controller implements DoctorActions; the frame and the panels only know that interface
            DoctorController controller = new DoctorController(new DoctorProtocol(), serverAddress);
            AppFrame frame = new AppFrame(controller);
            controller.setAppFrame(frame); // creates the login and registration screens
            controller.showLoginScreen();
            frame.setVisible(true);
        });
    }
}