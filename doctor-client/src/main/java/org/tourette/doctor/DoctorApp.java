package org.tourette.doctor;

import org.tourette.doctor.ui.controller.DoctorController;
import org.tourette.doctor.ui.view.AppFrame;

import javax.swing.*;

public class DoctorApp {
    public static void main(String[] args) {
        // Rule: Always initialize Swing components on the Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            try {
                // Optional: Set native look and feel
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }

            // Create the controller implementing DoctorActions
            DoctorController controller = new DoctorController();

            // Create the main window frame passing the actions
            AppFrame frame = new AppFrame(controller);
            controller.setAppFrame(frame);

            // Make the window visible
            frame.setVisible(true);
        });
    }
}