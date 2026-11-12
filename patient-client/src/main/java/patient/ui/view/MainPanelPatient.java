package patient.ui.view;

import patient.model.Patient;
import patient.ui.PatientActions;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class MainPanelPatient extends JPanel {
    // Define the colors
    private final Color PRIMARY_BLUE = new Color(11, 60, 93);   // Deep navy
    private final Color ACCENT_BLUE = new Color(29, 138, 201);  // Bright teal-blue
    private final Color BG_COLOR = new Color(245, 247, 250);    // Soft gray-blue

    // Components of the panel
    private JLabel nameValueLabel;
    private JLabel surnameValueLabel;
    private JLabel genderValueLabel;
    private JLabel emailValueLabel;
    private JLabel phoneValueLabel;
    private JLabel dobValueLabel;

    private JButton logOutButton;
    private JButton settingsButton;
    private JButton registerSymptomsButton;
    private JButton medicalReportsButton;
    private JButton doctorActionButton;

    // TODO adapt the panel's functionality --> remove hasDoctor and use patient.getDoctorID() == nul, etc.
    /*
    This panel has a dynamic button "doctorActionButton" that displays as "My doctor" if the patient has a doctor assigned
    (that is, if patient.getDoctorID() != null) or "Find a doctor if the patient does not have a doctor associated to them
    (if patient.getDoctorID() == null)

    To mock this behaviour, we will declare a boolean variable called hasDoctor and set it to false. When the user clicks on
    "find a doctor", this variable will be set to true.

    THIS VARIABLE SHOULD BE REMOVED WHEN THE BACKEND OF THE PROGRAM IS DEFINED !!!
     */
    private boolean hasDoctor = false;

    private Patient patient;

    private PatientActions patientActions;

    public MainPanelPatient(Patient patient, PatientActions patientActions) {
        this.patient = patient;
        this.patientActions = patientActions;

        setLayout(new BorderLayout(0, 15));
        setBackground(BG_COLOR);
        // We add an empty invisible margin around the edges of the panel with 15 pixel spacing from the top, bottom, left and right of the frame
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Set the header panel (logo + title + logout button)
        setHeaderPanel();
        /*
        Set the main content area: left sidebar (with account data and settings button) and 2x2 grid workspace
        (with my doctor / find a doctor, notification center, register signs & symptoms and my medical reports buttons).
         */
        JPanel mainPanel = new JPanel(new BorderLayout(15, 0));
        mainPanel.setBackground(BG_COLOR);
        createAccountSidebarPanel(mainPanel);

        // Set the main workspace
        createWorkspacePanel(mainPanel);

        // Set the listeners
        setUpListeners();

        add(mainPanel, BorderLayout.CENTER);
    }

    private void setHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(Color.WHITE);
        // We are creating a thin, gray-blue (color 220, 225, 230) border around the edge of the panel
        // Also, we create an inner border with 10 pixel spacing with the top/bottom and 15 with the left/right.
        headerPanel.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(220, 225, 230)),
                BorderFactory.createEmptyBorder(18, 15, 18, 15)));

        // Label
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
        //logoLabel.setHorizontalAlignment(SwingConstants.CENTER);
        //title.add(logoLabel);
        headerPanel.add(logoLabel, BorderLayout.WEST);

        JLabel titleLabel = new JLabel("PATIENT DASHBOARD", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(PRIMARY_BLUE);

        headerPanel.add(titleLabel, BorderLayout.CENTER);

        // Log Out button
        logOutButton = new JButton("⏻ Logout");
        logOutButton.setFont(new Font("Arial", Font.BOLD, 18));
        logOutButton.setForeground(Color.WHITE);
        logOutButton.setBackground(PRIMARY_BLUE);
        logOutButton.setBorderPainted(false); // hides the default button border that Swing sets
        logOutButton.setFocusPainted(false); // avoids a focus figure to be drawn around the button's label when it is clicked
        logOutButton.setOpaque(true); // to paint every button's pixel
        headerPanel.add(logOutButton, BorderLayout.EAST);

        add(headerPanel, BorderLayout.NORTH); // We add the panel with the logo, title and disconnect button to the top of the panel.
    }

    private void createAccountSidebarPanel(JPanel mainPanel){
        JPanel accountSidebarPanel = new JPanel();
        accountSidebarPanel.setLayout(new BoxLayout(accountSidebarPanel, BoxLayout.Y_AXIS));
        accountSidebarPanel.setBackground(Color.WHITE);
        accountSidebarPanel.setPreferredSize(new Dimension(220, 0));
        // In the previous line we set the width of the panel as fixed (220) and a variable height for the panel (0)!!
        accountSidebarPanel.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(220, 225, 230))
                , BorderFactory.createEmptyBorder(15, 15, 15, 15)));

        JLabel accountTitle = new JLabel("My account");
        accountTitle.setFont(new Font("Arial", Font.BOLD, 16));
        accountTitle.setForeground(PRIMARY_BLUE);
        accountTitle.setAlignmentX(Component.LEFT_ALIGNMENT); // we align the title towards the left
        accountSidebarPanel.add(accountTitle);
        accountSidebarPanel.add(Box.createVerticalStrut(15)); // creates a rigid and invisible component that has a fixed height of 15 pixels.
        // This adds vertical space between the "My account" title and the profile data

        // Sidebar components with account data
        nameValueLabel = addProfileField(accountSidebarPanel, "Name: ", patient.getName());
        surnameValueLabel = addProfileField(accountSidebarPanel, "Surname: ", patient.getSurname());
        emailValueLabel = addProfileField(accountSidebarPanel, "Email: ", patient.getEmail());
        phoneValueLabel = addProfileField(accountSidebarPanel, "Telephone: ", patient.getPhoneNumber());
        dobValueLabel = addProfileField(accountSidebarPanel, "Date Of Birth: ", patient.getDateOfBirth().toString());

        accountSidebarPanel.add(Box.createVerticalStrut(15));
        settingsButton = new JButton("⚙ Settings");
        settingsButton.setFont(new Font("Arial", Font.BOLD, 16));
        accountSidebarPanel.add(settingsButton);
        // TODO add settings button functionality!!

        mainPanel.add(accountSidebarPanel, BorderLayout.WEST);
    }

    private JLabel addProfileField(JPanel panel, String labelText, String patientsData) {
        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Arial", Font.BOLD, 12));
        label.setForeground(new Color(100, 110, 120));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(label);

        JLabel valueLabel = new JLabel(patientsData);
        valueLabel.setFont(new Font("Arial", Font.PLAIN, 13));
        valueLabel.setForeground(PRIMARY_BLUE);
        valueLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(valueLabel);
        panel.add(Box.createVerticalStrut(10)); // to separate vertically one line of data from the others

        return valueLabel;
    }

    private void createWorkspacePanel(JPanel mainPanel){
        JPanel workspacePanel = new JPanel(new GridLayout(2,2,15,15)); // grid of 2 columns and 2 rows with 15 pixel spacing
        workspacePanel.setBackground(BG_COLOR);

        // Button 1 of main workspace: Register signs & symptoms
        registerSymptomsButton = new JButton("Register Signs & Symptoms");
        registerSymptomsButton.setFont(new Font("Arial", Font.BOLD, 16));
        registerSymptomsButton.setBackground(ACCENT_BLUE);
        registerSymptomsButton.setForeground(PRIMARY_BLUE);
        registerSymptomsButton.setFocusPainted(false);
        registerSymptomsButton.setOpaque(true);
        registerSymptomsButton.setBorderPainted(false);

        workspacePanel.add(registerSymptomsButton);

        // Button 2 of main workspace: My medical reports
        medicalReportsButton = new JButton("My Medical Reports");
        medicalReportsButton.setFont(new Font("Arial", Font.BOLD, 16));
        medicalReportsButton.setForeground(PRIMARY_BLUE);
        medicalReportsButton.setBackground(Color.WHITE);
        medicalReportsButton.setFocusPainted(false);
        medicalReportsButton.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(220, 225, 230)),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)));
        workspacePanel.add(medicalReportsButton);


        // Button 3 of main workspace: Notification center
        JPanel notificationPanel = new JPanel(new BorderLayout());
        notificationPanel.setBackground(Color.WHITE);
        notificationPanel.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(220, 225, 230)),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)));
        JLabel notificationTitle = new JLabel("My Notifications");
        notificationTitle.setFont(new Font("Arial", Font.BOLD, 16));
        notificationTitle.setForeground(PRIMARY_BLUE);
        notificationPanel.add(notificationTitle, BorderLayout.NORTH);

        // TODO define the logic behind doctor's notifications for the patients getting here
        JTextArea notificationTextArea = new JTextArea("No new notifications");
        notificationTextArea.setEditable(false);
        notificationTextArea.setBackground(Color.WHITE);
        notificationPanel.add(new JScrollPane(notificationTextArea), BorderLayout.CENTER); // we create a scroll panel in case notifications are too many
        workspacePanel.add(notificationPanel);


        // Button 4 of main workspace: My doctor / Find a doctor
        doctorActionButton = new JButton();
        doctorActionButton.setFont(new Font("Arial", Font.BOLD, 16));
        doctorActionButton.setForeground(PRIMARY_BLUE);
        doctorActionButton.setBackground(Color.WHITE);
        doctorActionButton.setFocusPainted(false);
        doctorActionButton.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(220, 225, 230)),
                        BorderFactory.createEmptyBorder(10, 10, 10, 10)));

            // TODO UPDATE THESE LINES OF CODE --> they use the boolean hasDoctor variable
            if(!hasDoctor){
                doctorActionButton.setText("Find a doctor");
                // button = "Find a doctor" --> displays a table with available doctors
            } else{
                doctorActionButton.setText("My doctor");
                // Opens "My doctor" info & options
            }

        workspacePanel.add(doctorActionButton);

        mainPanel.add(workspacePanel, BorderLayout.CENTER);
    }


    private void setUpListeners() {
        ActionListener listener = new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                Object source = e.getSource();

                if (source == settingsButton) {
                    // redirect to AccountSettingsPanel
                    patientActions.showAccountSettingsScreen();
                } else if (source == logOutButton) {
                    // Redirect to disconnect method
                    patientActions.disconnect();
                } else if(source == registerSymptomsButton){
                    // Redirect to the panel of symptom and signal registration
                    patientActions.registerSymptomsAndSignals();
                } else if(source == medicalReportsButton){
                    // Redirect to the panel that shows a patient's medical reports
                    patientActions.showMedicalReports(); // should this method receive a patientID as parameter?

                } else if(source == doctorActionButton){
                    if(!hasDoctor){
                        patientActions.showDoctorSearchDialog(); // button = "Find a doctor" --> displays a table with available doctors
                    } else{
                        patientActions.showAssignedDoctorDetailsDialog(); // Opens "My doctor" info & options
                    }
                }
            }
        };

        settingsButton.addActionListener(listener);
        logOutButton.addActionListener(listener);
        registerSymptomsButton.addActionListener(listener);
        medicalReportsButton.addActionListener(listener);
        doctorActionButton.addActionListener(listener);
    }

    /**
     * This method is used in the PatientController in methods related to updating patient's personal data so that the patient's
     * principal menu display updated personal information of the logged in patient.
     */
    public void refreshPatientData() {
        if (patient != null) {
            if (nameValueLabel != null) nameValueLabel.setText(patient.getName());
            if (surnameValueLabel != null) surnameValueLabel.setText(patient.getSurname());
            if (emailValueLabel != null) emailValueLabel.setText(patient.getEmail());
            if (phoneValueLabel != null) phoneValueLabel.setText(patient.getPhoneNumber());
            if (dobValueLabel != null && patient.getDateOfBirth() != null) {
                dobValueLabel.setText(patient.getDateOfBirth().toString());
            }
        }
    }
}