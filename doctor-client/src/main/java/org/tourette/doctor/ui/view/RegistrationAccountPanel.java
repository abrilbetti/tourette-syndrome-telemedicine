package org.tourette.doctor.ui.view;

import org.tourette.doctor.ui.DoctorActions;

import javax.swing.*;
import java.awt.*;

import static org.tourette.doctor.ui.view.TicTrackStyle.*;

/**
 * doctor registration: username and password (typed twice).
 * the account and the doctor data are created together.
 */
public class RegistrationAccountPanel extends JPanel {

    private final DoctorActions doctorActions;

    private final JTextField usernameField;
    private final JPasswordField passwordField;
    private final JPasswordField confirmPasswordField;

    public RegistrationAccountPanel(DoctorActions doctorActions) {
        this.doctorActions = doctorActions;

        setLayout(new GridBagLayout());
        setBackground(BG_COLOR);
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.insets = new Insets(8, 12, 8, 12);
        constraints.fill = GridBagConstraints.HORIZONTAL;

        constraints.gridwidth = 2;
        constraints.gridx = 0;
        constraints.gridy = 0;
        JLabel logoLabel = logo(300);
        logoLabel.setHorizontalAlignment(SwingConstants.CENTER);
        add(logoLabel, constraints);

        constraints.gridy = 1;
        JLabel titleLabel = title("Doctor Registration (1/2)", 18);
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        add(titleLabel, constraints);

        constraints.gridy = 2;
        add(paragraph("Choose your username (3-30 letters, digits, '.', '_' or '-') and a password of at least "
                + "8 characters.", 300), constraints);

        usernameField = new JTextField(15);
        passwordField = new JPasswordField(15);
        confirmPasswordField = new JPasswordField(15);
        addRow(constraints, 3, "Username:", usernameField);
        addRow(constraints, 4, "Password:", passwordField);
        addRow(constraints, 5, "Repeat password:", confirmPasswordField);

        constraints.gridx = 0;
        constraints.gridy = 6;
        constraints.gridwidth = 2;
        JPanel buttonPanel = new JPanel(new GridLayout(1, 2, 10, 0));
        buttonPanel.setBackground(BG_COLOR);
        JButton backButton = secondaryButton("Back");
        JButton nextButton = primaryButton("Next");
        buttonPanel.add(backButton);
        buttonPanel.add(nextButton);
        add(buttonPanel, constraints);

        nextButton.addActionListener(e -> onNext());
        confirmPasswordField.addActionListener(e -> onNext());
        backButton.addActionListener(e -> {
            clearFields();
            doctorActions.showLoginScreen();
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

    private void onNext() {
        char[] password = passwordField.getPassword();
        char[] repeated = confirmPasswordField.getPassword();
        // the passwords are never left on the screen; the controller checks them and clears the arrays
        passwordField.setText("");
        confirmPasswordField.setText("");
        doctorActions.continueRegistration(usernameField.getText(), password, repeated);
    }

    private void clearFields() {
        usernameField.setText("");
        passwordField.setText("");
        confirmPasswordField.setText("");
    }
}





