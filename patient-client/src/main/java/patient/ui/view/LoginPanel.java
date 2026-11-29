package patient.ui.view;

import patient.exceptions.InvalidInputException;
import patient.ui.PatientActions;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class LoginPanel extends JPanel {

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JButton registerButton;
    private JButton forgotPasswordButton;
    private int row = 0; //variable to determine the y grid

    // Object of Actions so the listener can use it
    private PatientActions patientActions;

    // Color scheme matching the TicTrack logo
    private final Color PRIMARY_BLUE = new Color(11, 60, 93);   // Deep navy
    private final Color ACCENT_BLUE = new Color(29, 138, 201);  // Bright teal-blue
    private final Color BG_COLOR = new Color(245, 247, 250);    // Soft gray-blue

    /**
     * Constructor for the LoginPanel class.
     * @param patientActions receives an object of the PatientActions interface so that the panel knows what to trigger when clicked.
     */
    public LoginPanel(PatientActions patientActions){
        this.patientActions = patientActions;

        setLayout(new GridBagLayout());
        /* We are using GridBagLayout because it does not place components in fixed rows or rigid grids, but in a grid
        of cells where components can span across multiple rows and columns, resize differently, and align flexibly.
        The constraint object is used to determine where and how a component should be placed and resized.
         */
        setBackground(BG_COLOR);
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.insets = new Insets(12, 15, 12, 15); // we define the margins around the component
        // we set the insets so that the components are spaced with each other.
        constraints.fill = GridBagConstraints.HORIZONTAL;
        // if the component's display area is larger than the component's requested size, the component is stretched horizontally to fill the cell


        // Call to the method that sets the logo
        setTicTrackLogo(constraints, 0, row++, 2);

        // Set a short description to include below the logo
        setTicTrackDescription(constraints, 0, row++, 2);

        // Set the title label
        setPanelTitle(constraints, 0, row++, 2);

        // Set the username Label & Field
        setUsernameField(constraints, 0, row++, 1);

        // Set the password Label & Field
        setPasswordField(constraints, 0, row++, 1);

        // Set the Login Button
        setLoginButton(constraints, 0, row++, 2);

        // Set the Register & Forgot Password buttons
        setSecondaryButtons(constraints, 0, row++, 2);

        // Call the method to set up the listeners and wire them up
        setUpLoginButtonListeners();
    }

    /**
     * Method that sets the logo of TicTrack in the Login panel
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

    private void setTicTrackDescription(GridBagConstraints constraints, int gridx, int gridy, int gridwidth){
        constraints.gridx = gridx;
        constraints.gridy = gridy;
        constraints.gridwidth = gridwidth;
        constraints.anchor = GridBagConstraints.CENTER;

        String descriptionText = "Remote monitoring of Tourette Syndrome activity and physiological signals to empower data-driven patient care.";

        JTextArea descArea = new JTextArea(descriptionText);
        descArea.setFont(new Font("Arial", Font.ITALIC, 10));
        descArea.setForeground(new Color(85, 85, 85));
        descArea.setBackground(BG_COLOR);
        descArea.setEditable(false);
        descArea.setFocusable(false);
        descArea.setWrapStyleWord(true);
        descArea.setLineWrap(true);

        // Optional: set a preferred size so it wraps cleanly at your desired width
        descArea.setPreferredSize(new Dimension(280, 35));

        add(descArea, constraints);
    }

    private void setPanelTitle(GridBagConstraints constraints, int gridx, int gridy, int gridwidth){
        constraints.gridx = gridx;
        constraints.gridy = gridy;
        constraints.gridwidth = gridwidth;
        constraints.anchor = GridBagConstraints.CENTER;

        JLabel titleLabel = new JLabel("Login", SwingConstants.CENTER); // we center the title
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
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

    private void setLoginButton(GridBagConstraints constraints, int gridx, int gridy, int gridwidth){
        constraints.gridx = gridx;
        constraints.gridy = gridy;
        constraints.gridwidth = gridwidth;

        // Set the Login Button
        loginButton = new JButton("Login");
        loginButton.setBackground(ACCENT_BLUE);
        loginButton.setForeground(Color.WHITE);
        loginButton.setFont(new Font("Arial", Font.BOLD, 12));
        loginButton.setOpaque(true);
        loginButton.setBorderPainted(false);
        loginButton.setFocusPainted(false);
        add(loginButton, constraints);
    }

    private void setSecondaryButtons(GridBagConstraints constraints, int gridx, int gridy, int gridwidth){
        constraints.gridx = gridx; // left side of row 4
        constraints.gridy = gridy;
        constraints.gridwidth = gridwidth;

        JPanel secondaryButtonsPanel = new JPanel(new GridLayout(1, 2, 10, 0));
        secondaryButtonsPanel.setBackground(BG_COLOR);


        registerButton = new JButton("Register");
        registerButton.setFont(new Font("Arial", Font.PLAIN, 11));
        registerButton.setBackground(ACCENT_BLUE);
        registerButton.setForeground(Color.WHITE);
        registerButton.setOpaque(true);
        registerButton.setBorderPainted(false);
        registerButton.setFocusPainted(false);


        forgotPasswordButton = new JButton("Forgot Password");
        forgotPasswordButton.setFont(new Font("Arial", Font.PLAIN, 11));
        forgotPasswordButton.setBackground(ACCENT_BLUE);
        forgotPasswordButton.setForeground(Color.WHITE);
        forgotPasswordButton.setOpaque(true);
        forgotPasswordButton.setBorderPainted(false);
        forgotPasswordButton.setFocusPainted(false);

        secondaryButtonsPanel.add(registerButton);
        secondaryButtonsPanel.add(forgotPasswordButton);

        add(secondaryButtonsPanel, constraints);
    }

    /**
     * Configures the listeners of the login panel.
     * Collects and validates the login credentials and delegates authentication and navigation operations to PatientController.
     */
    private void setUpLoginButtonListeners() {
        ActionListener buttonListener = new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                Object source = e.getSource(); // we retrieve the source from the created action event object to differentiate between responses

                if(source == loginButton){ // if the source was a click on the login button
                    // Retrieve the credentials
                    String username = usernameField.getText();
                    String password = String.valueOf(passwordField.getPassword());

                    // Validate the credentials locally
                    if(username.isBlank() || password.isBlank()){
                        JOptionPane.showMessageDialog(LoginPanel.this,
                                "Please enter a valid username/password",
                                " Validation Error",
                                JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                    try {
                        // Delegate the authentication to PatientController
                        patientActions.login(username, password);
                    } catch (InvalidInputException ex) {
                        JOptionPane.showMessageDialog(
                                LoginPanel.this, ex.getMessage(),
                                "Validation Error",
                                JOptionPane.WARNING_MESSAGE);
                    } finally{
                        // Clear the password for security reasons
                        passwordField.setText("");
                    }
                } else if(source == registerButton){
                    // Clear credentials before leaving the login panel
                    usernameField.setText("");
                    passwordField.setText("");

                    // Navigate to the first registration step
                    patientActions.showRegistrationAccountPanel();
                } else if(source == forgotPasswordButton) {
                    JOptionPane.showMessageDialog(LoginPanel.this,
                            "Password recovery is not available yet.",
                            "Password Recovery", JOptionPane.INFORMATION_MESSAGE);
                }
            }
        };
        loginButton.addActionListener(buttonListener);
        forgotPasswordButton.addActionListener(buttonListener);
        registerButton.addActionListener(buttonListener);
    }
}