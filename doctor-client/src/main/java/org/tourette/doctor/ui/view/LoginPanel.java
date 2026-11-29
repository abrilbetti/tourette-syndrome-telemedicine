package org.tourette.doctor.ui.view;

import org.tourette.doctor.ui.DoctorActions;

import javax.swing.*;
import java.awt.*;

import static org.tourette.doctor.ui.view.TicTrackStyle.*;

/**
 * Login screen of the doctor application. Besides the username and the password, the doctor writes the address of
 * the hospital server, because the doctor application can run on another computer (for example 192.168.1.20).
 * The address of the server is shown in the administrator window of the server.
 */
public class LoginPanel extends JPanel {

    private final DoctorActions doctorActions;

    private final JTextField serverField;
    private final JTextField usernameField;
    private final JPasswordField passwordField;

    /**
     * @param doctorActions        controller that does the login
     * @param defaultServerAddress address written at the start (normally "localhost")
     */
    public LoginPanel(DoctorActions doctorActions, String defaultServerAddress) {
        this.doctorActions = doctorActions;

        setLayout(new GridBagLayout()); // GridBagLayout: flexible grid of cells, centered in the window
        setBackground(BG_COLOR);
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.insets = new Insets(8, 15, 8, 15);   // space around each component
        constraints.fill = GridBagConstraints.HORIZONTAL; // components fill the width of their cell

        // Logo, description and title use the two columns
        constraints.gridwidth = 2;
        constraints.gridx = 0;
        constraints.gridy = 0;
        JLabel logoLabel = logo(300);
        logoLabel.setHorizontalAlignment(SwingConstants.CENTER);
        add(logoLabel, constraints);

        constraints.gridy = 1;
        add(paragraph("<i>Doctor access: review the questionnaires and the ECG/EMG recordings that your patients "
                + "with Tourette syndrome send from home.</i>", 300), constraints);

        constraints.gridy = 2;
        JLabel titleLabel = title("Doctor Login", 20);
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        add(titleLabel, constraints);

        // Fields: label in column 0, field in column 1
        serverField = new JTextField(defaultServerAddress, 18);
        usernameField = new JTextField(18);
        passwordField = new JPasswordField(18);
        addRow(constraints, 3, "Server address:", serverField);
        addRow(constraints, 4, "Username:", usernameField);
        addRow(constraints, 5, "Password:", passwordField);

        constraints.gridx = 0;
        constraints.gridy = 6;
        constraints.gridwidth = 2;
        JButton loginButton = primaryButton("Login");
        add(loginButton, constraints);

        constraints.gridy = 7;
        JButton registerButton = secondaryButton("Create a doctor account");
        add(registerButton, constraints);

        constraints.gridy = 8;
        add(paragraph("New accounts must be approved by the administrator of the hospital before the first login.", 300),
                constraints);

        // Listeners
        loginButton.addActionListener(e -> onLogin());
        passwordField.addActionListener(e -> onLogin()); // Enter in the password field = Login
        registerButton.addActionListener(e -> {
            passwordField.setText("");
            doctorActions.startRegistration(serverField.getText());
        });
    }

    private void addRow(GridBagConstraints constraints, int row, String text, JComponent field) {
        constraints.gridwidth = 1;
        constraints.gridy = row;
        constraints.gridx = 0;
        add(fieldLabel(text), constraints);
        constraints.gridx = 1;
        add(field, constraints);
    }

    private void onLogin() {
        String username = usernameField.getText();
        char[] password = passwordField.getPassword(); // char[] instead of String: it can be erased after use
        if (username.isBlank() || password.length == 0) {
            JOptionPane.showMessageDialog(this, "Please enter your username and password", "Login",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        passwordField.setText(""); // the password is never left on the screen
        doctorActions.login(serverField.getText(), username, password); // the controller clears the array
    }
}









