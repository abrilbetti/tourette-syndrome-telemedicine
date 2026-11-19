package patient.ui.view;

import org.tourette.common.model.Patient;
import patient.ui.PatientActions;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * This class contains the code of the GUI where a Patient can access settings in order to change some of their personal information.
 */
public class AccountSettingsPanel extends JPanel {
    private final Color PRIMARY_BLUE = new Color(11, 60, 93);   // Deep navy
    private final Color ACCENT_BLUE = new Color(29, 138, 201);  // Bright teal-blue
    private final Color BG_COLOR = new Color(245, 247, 250);    // Soft gray-blue

    // Components
    private JTextField nameField;
    private JTextField surnameField;
    private JTextField passwordField;
    private JTextField emailField;
    private JTextField phoneField;
    private JTextField dobField;

    private JButton saveButton;
    private JButton backButton;

    private Patient patient;
    private PatientActions patientActions;

    public AccountSettingsPanel(Patient patient, PatientActions patientActions) {
        this.patient = patient;
        this.patientActions = patientActions;

        setLayout(new BorderLayout(0,15));
        setBackground(BG_COLOR);
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Set header panel
        setHeaderPanel();

        // Set the center panel
        setRemainingOfPanel();

        // Set up the listeners
        setUpListeners();
    }

    private void setHeaderPanel(){
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(Color.WHITE);
        headerPanel.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(220, 225, 230)),
                BorderFactory.createEmptyBorder(18, 15, 18, 15)));

        JLabel titleLabel = new JLabel("Account Settings", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titleLabel.setForeground(PRIMARY_BLUE);
        headerPanel.add(titleLabel, BorderLayout.CENTER);

        add(headerPanel, BorderLayout.NORTH);
    }

    private void setRemainingOfPanel(){
        JPanel remainingPanel = new JPanel(new GridBagLayout());
        remainingPanel.setBackground(BG_COLOR);

        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(220, 225, 230)),
                BorderFactory.createEmptyBorder(18, 15, 18, 15)));

        GridBagConstraints constraints = new GridBagConstraints();
        constraints.insets = new Insets(10, 10, 10, 10);
        constraints.fill = GridBagConstraints.HORIZONTAL;

        JLabel instructionLabel = new JLabel("Change my personal data");
        instructionLabel.setFont(new Font("Arial", Font.BOLD, 13));
        instructionLabel.setForeground(PRIMARY_BLUE);

        constraints.gridx = 0;
        constraints.gridy = 0;
        constraints.gridwidth = 2;
        card.add(instructionLabel, constraints);

        // Reset the gridwidth
        constraints.gridwidth = 1;
        constraints.gridy++;

        // Components
        nameField = addFieldsRow(card, constraints, "Name:");
        surnameField = addFieldsRow(card, constraints, "Surname:");
        emailField = addFieldsRow(card, constraints, "Email:");
        phoneField = addFieldsRow(card, constraints, "Phone Number:");
        dobField = addFieldsRow(card, constraints, "Date of Birth (YYYY-MM-DD):");

        // Constraints for Back and Save buttons
        constraints.gridx = 0;
        constraints.gridy++;
        constraints.gridwidth = 2;
        constraints.insets = new Insets(20, 10, 10, 10);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        buttonPanel.setBackground(Color.WHITE);

        // Buttons:
        backButton = new JButton("Back");
        backButton.setFont(new Font("Arial", Font.BOLD, 14));
        backButton.setForeground(PRIMARY_BLUE);
        backButton.setBackground(Color.WHITE);
        backButton.setFocusPainted(false);
        backButton.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(220, 225, 230)),
                BorderFactory.createEmptyBorder(8, 20, 8, 20)));
        buttonPanel.add(backButton);

        saveButton = new JButton("Save Changes");
        saveButton.setFont(new Font("Arial", Font.BOLD, 14));
        saveButton.setForeground(Color.WHITE);
        saveButton.setBackground(ACCENT_BLUE);
        saveButton.setFocusPainted(false);
        saveButton.setOpaque(true);
        saveButton.setBorderPainted(false);

        saveButton.setBorder(BorderFactory.createEmptyBorder(9, 20, 9, 20));
        buttonPanel.add(saveButton);

        card.add(buttonPanel, constraints);

        remainingPanel.add(card);

        add(remainingPanel, BorderLayout.CENTER);
    }

    private JTextField addFieldsRow(JPanel panel, GridBagConstraints constraints, String labelText) {
        constraints.gridx = 0;
        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Arial", Font.BOLD, 14));
        label.setForeground(PRIMARY_BLUE);
        panel.add(label, constraints);

        constraints.gridx = 1;
        JTextField textField;
        if(labelText.equals("Name:") && patient.getName() != null){
            textField = new JTextField(patient.getName(), 20);
        } else if(labelText.equals("Surname:") && patient.getSurname() != null){
            textField = new JTextField(patient.getSurname(), 20);
        } else if(labelText.equals("Email:") && patient.getEmail() != null){
            textField = new JTextField(patient.getEmail(), 20);
        } else if(labelText.equals("Phone Number:") && patient.getPhoneNumber() != null){
            textField = new JTextField(patient.getPhoneNumber(), 20);
        } else if(labelText.equals("Date of Birth (YYYY-MM-DD):") && patient.getDateOfBirth() != null){
            textField = new JTextField(patient.getDateOfBirth().toString(), 20);
            // TODO I DO NOT KNOW IF THIS IS OK
        } else{
            textField = new JTextField(20);
            // TODO CHANGE THIS --> not appropriate
        }
        textField.setFont(new Font("Arial", Font.PLAIN, 14));
        textField.setPreferredSize(new Dimension(250, 30));
        panel.add(textField, constraints);

        constraints.gridy++;
        return textField;
    }

    private void setUpListeners() {
        ActionListener listener = new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                Object source = e.getSource();

                if (source == saveButton) {
                    String updatedName = nameField.getText().trim();
                    String updatedSurname = surnameField.getText().trim();
                    String updatedEmail = emailField.getText().trim();
                    String updatedPhone = phoneField.getText().trim();
                    String updatedDob = dobField.getText().trim();
                    // redirect to AccountSettingsPanel
                   patientActions.updatePatientData(updatedName, updatedSurname, updatedEmail, updatedPhone, updatedDob);
                } else if (source == backButton) {
                    // Redirect to disconnect method
                   patientActions.showMainPanelPatient();
                }
            }
        };

        saveButton.addActionListener(listener);
        backButton.addActionListener(listener);
    }
}
