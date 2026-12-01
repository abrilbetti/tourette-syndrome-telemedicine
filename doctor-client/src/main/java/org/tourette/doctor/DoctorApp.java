package org.tourette.doctor;

import org.tourette.doctor.infrastructure.protocol.DoctorProtocol;
import org.tourette.doctor.infrastructure.network.ServerAddressConfig;
import org.tourette.doctor.ui.controller.DoctorController;
import org.tourette.doctor.ui.view.AppFrame;

import javax.swing.*;

/**
 * starts the TicTrack doctor application. It is a separate application from the server and the patient
 * application, so it can run on another computer. The address of the server written in the login screen at the start
 * comes from the file tictrack.properties (see ServerAddressConfig; without the file: localhost). The doctor can still
 * change it in the login screen.
 *
 * Optional argument: an address that replaces the one of the file, for example {@code 192.168.1.20}.
 * (default: localhost).
 */
public class DoctorApp {

    public static void main(String[] args) {
        //address of the hospital server: program argument> tictrack.properties >localhost
        String serverAddress = (args.length > 0 && !args[0].isBlank())
                ? args[0].trim()
                : ServerAddressConfig.load().toAddressText();
        //rule: always create Swing components on the Event Dispatch Thread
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