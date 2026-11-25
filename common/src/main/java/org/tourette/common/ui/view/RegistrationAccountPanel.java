package org.tourette.common.ui.view;

import org.tourette.common.model.User;
import org.tourette.common.model.enums.Role;
import org.tourette.common.ui.CommonActions;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class RegistrationAccountPanel extends JPanel {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JPasswordField confirmPasswordField;
    private JComboBox<Role> roleComboBox;
    private JButton nextButton;
    private JButton backButton;

    private int row = 0;
    private CommonActions commonActions;

    // Color scheme matching the TicTrack logo
    private final Color PRIMARY_BLUE = new Color(11, 60, 93);   // Deep navy
    private final Color ACCENT_BLUE = new Color(29, 138, 201);  // Bright teal-blue
    private final Color BG_COLOR = new Color(245, 247, 250);    // Soft gray-blue

    public RegistrationAccountPanel(CommonActions commonActions) {
        this.commonActions = commonActions;

        setLayout(new GridBagLayout());
        setBackground(BG_COLOR);

        GridBagConstraints constraints = new GridBagConstraints();
        constraints.insets = new Insets(8, 12, 8, 12);
        constraints.fill = GridBagConstraints.HORIZONTAL;

        // Call to the method that sets the logo
        setTicTrackLogo(constraints, 0, row++, 2);

        // Set the Panel Title
        setPanelTitle(constraints, 0, row++, 2);

        // Set the username Label & Field
        setUsernameField(constraints, 0, row++, 1);

        // Set the password Label & Field
        setPasswordField(constraints, 0, row++, 1);

        // Set the password Label & Field
        setConfirmPasswordField(constraints, 0, row++, 1);

        // Set the role
        setRoleField(constraints, row++);

        // Set the Navigation Buttons (Back & Next)
        setNavigationButtons(constraints, row++);

        // Setup Listeners
        setUpListeners();
    }

    /**
     * Method that sets the logo of TicTrack in the Login panel
     * @param constraints
     * @param gridx
     * @param gridy
     * @param gridwidth
     */
    private void setTicTrackLogo(GridBagConstraints constraints, int gridx, int gridy, int gridwidth){
        // Set the Logo image
        constraints.gridx = gridx;
        constraints.gridy = gridy;
        constraints.gridwidth = gridwidth;
        constraints.anchor = GridBagConstraints.CENTER;

        JLabel logoLabel = new JLabel();
        try{
            // Load logo from resources
            ImageIcon originalIcon = new ImageIcon(getClass().getResource("/TicTrack_Logo.png"));
            // Scale logo down
            Image scaledImage = originalIcon.getImage().getScaledInstance(300, -1, Image.SCALE_SMOOTH);
            logoLabel.setIcon(new ImageIcon(scaledImage));
        } catch (Exception e){
            // Fallback text if logo file isn't found yet
            logoLabel.setText(" [ TicTrack Logo ] ");
            logoLabel.setFont(new Font("Arial", Font.BOLD, 16));
            logoLabel.setForeground(PRIMARY_BLUE);
        }
        logoLabel.setHorizontalAlignment(SwingConstants.CENTER);
        add(logoLabel, constraints);
    }

    private void setPanelTitle(GridBagConstraints constraints, int gridx, int gridy, int gridwidth) {
        constraints.gridx = gridx;
        constraints.gridy = gridy;
        constraints.gridwidth = gridwidth;
        constraints.anchor = GridBagConstraints.CENTER;

        JLabel titleLabel = new JLabel("Registration (1/2)", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titleLabel.setForeground(PRIMARY_BLUE);
        add(titleLabel, constraints);
    }

    private void setUsernameField(GridBagConstraints constraints, int gridx, int gridy, int gridwidth){
        constraints.gridx = gridx;
        constraints.gridy = gridy;
        constraints.gridwidth = gridwidth;

        // Set the username Label
        JLabel userLabel = new JLabel("Username:");
        userLabel.setForeground(PRIMARY_BLUE);
        userLabel.setFont(new Font("Arial", Font.BOLD, 12));
        add(userLabel, constraints);

        // Username field
        constraints.gridx = 1;
        usernameField = new JTextField(15);
        add(usernameField, constraints);
    }

    private void setPasswordField(GridBagConstraints constraints, int gridx, int gridy, int gridwidth){
        constraints.gridx = gridx;
        constraints.gridy = gridy;
        constraints.gridwidth = gridwidth;

        // Set the username label
        JLabel passwordLabel = new JLabel("Password:");
        passwordLabel.setForeground(PRIMARY_BLUE);
        passwordLabel.setFont(new Font("Arial", Font.BOLD, 12));
        add(passwordLabel, constraints);

        // Password field
        constraints.gridx = 1;
        passwordField = new JPasswordField(15);
        add(passwordField, constraints);
    }

    private void setConfirmPasswordField(GridBagConstraints constraints, int gridx, int gridy, int gridwidth){
        constraints.gridx = gridx;
        constraints.gridy = gridy;
        constraints.gridwidth = gridwidth;

        // Set the username label
        JLabel confirmedPasswordLabel = new JLabel("Confirm password:");
        confirmedPasswordLabel.setForeground(PRIMARY_BLUE);
        confirmedPasswordLabel.setFont(new Font("Arial", Font.BOLD, 12));
        add(confirmedPasswordLabel, constraints);

        // Password field
        constraints.gridx = 1;
        confirmPasswordField = new JPasswordField(15);
        add(confirmPasswordField, constraints);
    }

    private void setRoleField(GridBagConstraints constraints, int currentRow) {
        constraints.gridwidth = 1;

        constraints.gridx = 0;
        constraints.gridy = currentRow;
        JLabel genderLabel = new JLabel("Role:");
        genderLabel.setForeground(PRIMARY_BLUE);
        genderLabel.setFont(new Font("Arial", Font.BOLD, 12));
        add(genderLabel, constraints);

        constraints.gridx = 1;
        constraints.gridy = currentRow;
        roleComboBox = new JComboBox<>(new Role[] { Role.DOCTOR, Role.PATIENT });
        add(roleComboBox, constraints);
    }

    private void setNavigationButtons(GridBagConstraints constraints, int currentRow) {
        constraints.gridx = 0;
        constraints.gridy = currentRow;
        constraints.gridwidth = 2;

        JPanel buttonPanel = new JPanel(new GridLayout(1, 2, 10, 0));
        buttonPanel.setBackground(BG_COLOR);

        backButton = new JButton("Back");
        backButton.setBackground(new Color(120, 144, 156)); // Muted gray-blue for back
        backButton.setForeground(Color.WHITE);
        backButton.setOpaque(true);
        backButton.setBorderPainted(false);
        backButton.setFocusPainted(false);

        nextButton = new JButton("Next: Personal Info");
        nextButton.setBackground(ACCENT_BLUE);
        nextButton.setForeground(Color.WHITE);
        nextButton.setOpaque(true);
        nextButton.setBorderPainted(false);
        nextButton.setFocusPainted(false);

        buttonPanel.add(backButton);
        buttonPanel.add(nextButton);

        add(buttonPanel, constraints);
    }

    private void setUpListeners() {
        ActionListener listener = new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                Object source = e.getSource();

                if (source == nextButton) {
                    String username = usernameField.getText().trim();
                    String password = passwordField.getText().trim();
                    String confirmPassword = confirmPasswordField.getText().trim();
                    Role selectedRole = (Role) roleComboBox.getSelectedItem();

                    if (username.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
                        JOptionPane.showMessageDialog(RegistrationAccountPanel.this,
                                "Username and password fields cannot be empty.",
                                "Validation Error",
                                JOptionPane.WARNING_MESSAGE);
                        return;
                    } else if(!password.equals(confirmPassword)) {
                        JOptionPane.showMessageDialog(RegistrationAccountPanel.this,
                                "Passwords do not match!",
                                "Validation Error",
                                JOptionPane.WARNING_MESSAGE);
                        return;
                    } else{
                        // We create a user object with null ID since the userID is assigned by the DB once the user is introduced in the DB
                        User user = new User(null, username, password, selectedRole);
                        // We set the application's flow to continue through the personal information registration
                        commonActions.registerUser(user);
                    }

                    // TODO: Save personal data temporarily and navigate to Account panel
                    JOptionPane.showMessageDialog(RegistrationAccountPanel.this,
                            "Username and password saved!");

                } else if (source == backButton) {
                    // Navigate back to the Login panel via the Navigator
                    commonActions.showLoginScreen();
                }

                // We reset the fields after interaction with a button
                usernameField.setText("");
                passwordField.setText("");
                confirmPasswordField.setText("");
            }
        };

        nextButton.addActionListener(listener);
        backButton.addActionListener(listener);
    }
}
