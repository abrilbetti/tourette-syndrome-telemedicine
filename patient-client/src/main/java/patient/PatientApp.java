package patient;

import org.tourette.common.ui.view.AppFrame;
import patient.infrastructure.network.PatientServerConnection;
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

            // TODO CREATE THE PATIENT SERVER CONNECTION OBJECT !!!
            //PatientServerConnection psConnection = new PatientServerConnection();
            // Create the controller implementing DoctorActions
            ///PatientController controller = new PatientController();

            // Create the main window frame passing the actions
            ///AppFrame frame = new AppFrame(controller);
            ///controller.setAppFrame(frame);

            // Make the window visible
            ///frame.setVisible(true);
        });
    }
}
