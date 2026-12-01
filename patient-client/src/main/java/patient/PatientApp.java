package patient;

import patient.infrastructure.network.PatientServerConnection;
import patient.infrastructure.network.ServerAddressConfig;
import patient.ui.view.AppFrame;
import patient.ui.controller.PatientController;

import javax.swing.*;

/**
 * This class initializes the application components and starts the application.
 */
public class PatientApp {
    public static void main(String[] args) {
        // Rule: Always initialize Swing components on the Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            try {
                // Optional: Set native look and feel
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }



            // Address of the hospital server: read from tictrack.properties (if there is no file: localhost:9000)
            ServerAddressConfig serverAddress = ServerAddressConfig.load();

            // Create the connection (it is opened later, with the first request: login or registration)
            PatientServerConnection patientServerConnection =
                    new PatientServerConnection(serverAddress.getHost(), serverAddress.getPort());
            // Create the controller
            PatientController controller = new PatientController(patientServerConnection);

            // Create the main window frame passing the actions
            AppFrame frame = new AppFrame(controller);
            controller.setAppFrame(frame);
            controller.showLoginPanel(); // we show the log in panel first

            // Make the window visible
            frame.setVisible(true);
        });
    }
}
