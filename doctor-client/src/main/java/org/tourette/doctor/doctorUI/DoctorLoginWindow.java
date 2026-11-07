package org.tourette.doctor.doctorUI;

import javax.swing.*;
import java.awt.*;

public class DoctorLoginWindow extends JFrame {
    public DoctorLoginWindow() {
        super("Doctor Login");
        setSize(350, 200); // this determines the size of the window
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); // defines what happens when the user clicks the 'X' button
        setLocationRelativeTo(null); // To center the window
        setResizable(false); // to prevent the user from resizing the window
    }

    public static void main(String[] args) {
        // Run the window on the Swing event dispatch thread
        SwingUtilities.invokeLater(() -> {
            new DoctorLoginWindow().setVisible(true);
        });
    }
}
