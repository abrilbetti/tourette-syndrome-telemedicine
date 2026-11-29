package patient;

import patient.infrastructure.network.PatientServerConnection;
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


            // Create the connection TODO THIS MUST BE FIXED, WE NEED TO ESTABLISH CONNECTION WITH THE SERVER IN ORDER TO RUN THIS CLASS
            PatientServerConnection patientServerConnection = new PatientServerConnection("localhost", 9000);
            // Create the controller
            PatientController controller = new PatientController(patientServerConnection);

            // Create the main window frame passing the actions
            AppFrame frame = new AppFrame(controller);
            controller.setAppFrame(frame);
            controller.showLoginScreen(); // we show the log in panel first

            // Make the window visible
            frame.setVisible(true);
        });
    }
}
