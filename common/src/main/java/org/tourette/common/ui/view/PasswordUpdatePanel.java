package org.tourette.common.ui.view;
import org.tourette.common.ui.CommonActions;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class PasswordUpdatePanel extends JPanel{
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JPasswordField confirmPasswordField;
    private JButton nextButton;
    private JButton backButton;

    private int row = 0;
    private CommonActions commonActions;

    // Color scheme matching the TicTrack logo and LoginPanel
    private final Color PRIMARY_BLUE = new Color(11, 60, 93);   // Deep navy
    private final Color BUTTON_BLUE = new Color(52, 152, 219);  // Light blue for buttons
    private final Color BG_COLOR = new Color(245, 247, 250);    // Soft gray-blue background

    /**
     * Constructor for the ForgotPasswordPanel class.
     *
     * @param actions receives an object of the DoctorActions interface so that
     * the panel knows what to trigger when clicked.
     */
    public PasswordUpdatePanel(CommonActions actions){
        this.commonActions = actions;

        setLayout(new GridBagLayout());
        setBackground(BG_COLOR);

        GridBagConstraints constraints = new GridBagConstraints();
        constraints.insets = new Insets(8, 12, 8, 12);
        constraints.fill = GridBagConstraints.HORIZONTAL;

        // Call to the method that sets the logo
        setTicTrackLogo(constraints, 0, row++, 2);

        // Set the panel title
        setPanelTitle(constraints, 0, row++, 2);

        // Set the username/email input field
        setInputField(constraints, row++);

        // Set the new password field
        setPasswordField(constraints, 0, row++, 1);

        // Set the "confirm new password" field
        setConfirmPasswordField(constraints, 0, row++, 1);

        // Set the action buttons (Submit & Back)
        setButtons(constraints, row++);

        // Call the method to set up button listeners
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

    /**
     * Method that sets the panel title label
     */
    private void setPanelTitle(GridBagConstraints constraints, int gridx, int gridy, int gridwidth){
        constraints.gridx = gridx;
        constraints.gridy = gridy;
        constraints.gridwidth = gridwidth;
        constraints.anchor = GridBagConstraints.CENTER;

        JLabel titleLabel = new JLabel("Password Update", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titleLabel.setForeground(PRIMARY_BLUE);
        add(titleLabel, constraints);
    }

    /**
     * Method that sets the username input label and text field
     */
    private void setInputField(GridBagConstraints constraints, int currentRow) {
        constraints.gridwidth = 1;

        // Username Label
        constraints.gridx = 0;
        constraints.gridy = currentRow;
        JLabel label = new JLabel("Username:");
        label.setForeground(PRIMARY_BLUE);
        label.setFont(new Font("Arial", Font.BOLD, 12));
        add(label, constraints);

        // Username Field
        constraints.gridx = 1;
        constraints.gridy = currentRow;
        usernameField = new JTextField(15);
        add(usernameField, constraints);
    }

    /**
     * Method that sets the password
     */
    private void setPasswordField(GridBagConstraints constraints, int gridx, int gridy, int gridwidth){
        constraints.gridx = gridx;
        constraints.gridy = gridy;
        constraints.gridwidth = gridwidth;

        // Set the username label
        JLabel passwordLabel = new JLabel("New Password:");
        passwordLabel.setForeground(PRIMARY_BLUE);
        passwordLabel.setFont(new Font("Arial", Font.BOLD, 12));
        add(passwordLabel, constraints);

        // Password field
        constraints.gridx = 1;
        passwordField = new JPasswordField(15);
        add(passwordField, constraints);
    }

    /**
     * Method that sets the confirmed password
     */
    private void setConfirmPasswordField(GridBagConstraints constraints, int gridx, int gridy, int gridwidth){
        constraints.gridx = gridx;
        constraints.gridy = gridy;
        constraints.gridwidth = gridwidth;

        // Set the username label
        JLabel confirmedPasswordLabel = new JLabel("Confirm new password:");
        confirmedPasswordLabel.setForeground(PRIMARY_BLUE);
        confirmedPasswordLabel.setFont(new Font("Arial", Font.BOLD, 12));
        add(confirmedPasswordLabel, constraints);

        // Password field
        constraints.gridx = 1;
        confirmPasswordField = new JPasswordField(15);
        add(confirmPasswordField, constraints);
    }

    /**
     * Method that sets the submit and back navigation buttons
     */
    private void setButtons(GridBagConstraints constraints, int currentRow) {
        constraints.gridx = 0;
        constraints.gridy = currentRow;
        constraints.gridwidth = 2;

        JPanel buttonPanel = new JPanel(new GridLayout(1, 2, 10, 0));
        buttonPanel.setBackground(BG_COLOR);

        backButton = new JButton("Back to Login");
        backButton.setFont(new Font("Arial", Font.PLAIN, 11));
        backButton.setBackground(new Color(120, 144, 156)); // Neutral gray-blue for back action
        backButton.setForeground(Color.WHITE);
        backButton.setOpaque(true);
        backButton.setBorderPainted(false);
        backButton.setFocusPainted(false);

        nextButton = new JButton("Reset Password");
        nextButton.setFont(new Font("Arial", Font.BOLD, 11));
        nextButton.setBackground(BUTTON_BLUE);
        nextButton.setForeground(Color.WHITE);
        nextButton.setOpaque(true);
        nextButton.setBorderPainted(false);
        nextButton.setFocusPainted(false);

        buttonPanel.add(backButton);
        buttonPanel.add(nextButton);

        add(buttonPanel, constraints);
    }

    /**
     * Instantiates action listeners for handling submissions and navigation
     */
    private void setUpListeners(){
        ActionListener listener = new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                Object o = e.getSource();

                if(o == nextButton){
                    String username = usernameField.getText().trim();
                    String password = String.valueOf(passwordField.getPassword());
                    String confirmPassword = String.valueOf(confirmPasswordField.getPassword());
                    if(username.isEmpty()){
                        JOptionPane.showMessageDialog(PasswordUpdatePanel.this,
                                "Please enter your username.",
                                "Validation Error",
                                JOptionPane.WARNING_MESSAGE);
                        return;
                    } else if(password.isEmpty() || confirmPassword.isEmpty()){
                        JOptionPane.showMessageDialog(PasswordUpdatePanel.this,
                                "Please enter valid passwords.",
                                "Validation Error",
                                JOptionPane.WARNING_MESSAGE);
                        return;
                    } else if(!password.equals(confirmPassword)){
                        JOptionPane.showMessageDialog(PasswordUpdatePanel.this,
                                "The passwords do not match!",
                                "Validation Error",
                                JOptionPane.WARNING_MESSAGE);
                        return;
                    } else{
                        JOptionPane.showMessageDialog(PasswordUpdatePanel.this,
                                "Password successfully updated!");
                        commonActions.showPasswordUpdateScreen(username.toString(), password.toString());
                        // TODO what should I do here?
                        // I am making the user log in after changing the password, but I should also call an update method of the JDBC to update the password in the DB
                        commonActions.showLoginScreen();
                    }
                } else if(o == backButton){

                    commonActions.showLoginScreen();
                    JOptionPane.showMessageDialog(PasswordUpdatePanel.this, "Returning to login...");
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
