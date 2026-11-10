package org.tourette.doctor.ui.view;

import org.tourette.common.model.Gender;
import org.tourette.doctor.model.Specialty;
import org.tourette.doctor.ui.DoctorActions;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class DoctorRegistrationPersonalInfoPanel extends JPanel {
    private JTextField nameField;
    private JTextField surnameField;
    // Both Specialty and Gender are enums and will be displayed as drop down menus
    private JComboBox<Specialty> specialtyComboBox;
    private JComboBox<Gender> genderComboBox;
    private JButton nextButton;
    private JButton backButton;

    private int row = 0;
    private DoctorActions doctorActions;

    // Color scheme matching the TicTrack logo
    private final Color PRIMARY_BLUE = new Color(11, 60, 93);   // Deep navy
    private final Color ACCENT_BLUE = new Color(29, 138, 201);  // Bright teal-blue
    private final Color BG_COLOR = new Color(245, 247, 250);    // Soft gray-blue

    public DoctorRegistrationPersonalInfoPanel(DoctorActions doctorActions) {
        this.doctorActions = doctorActions;

        setLayout(new GridBagLayout());
        setBackground(BG_COLOR);

        GridBagConstraints constraints = new GridBagConstraints();
        constraints.insets = new Insets(8, 12, 8, 12);
        constraints.fill = GridBagConstraints.HORIZONTAL;

        // Call to the method that sets the logo
        setTicTrackLogo(constraints, 0, row++, 2);

        // Set the Panel Title
        setPanelTitle(constraints, 0, row++, 2);

        // Set the Name Field
        setNameField(constraints, 0, row++, 1);

        // Set the Surname Field
        setSurnameField(constraints, 0, row++, 1);

        // Set the Specialty Dropdown
        setSpecialtyField(constraints, 0, row++, 1);

        // Set the Gender Dropdown
        setGenderField(constraints, 0, row++, 1);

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

        JLabel titleLabel = new JLabel("Doctor Registration (2/2)", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titleLabel.setForeground(PRIMARY_BLUE);
        add(titleLabel, constraints);
    }

    private void setNameField(GridBagConstraints constraints, int gridx, int gridy, int gridwidth) {
        constraints.gridx = gridx;
        constraints.gridy = gridy;
        constraints.gridwidth = gridwidth;

        JLabel nameLabel = new JLabel("Name:");
        nameLabel.setForeground(PRIMARY_BLUE);
        nameLabel.setFont(new Font("Arial", Font.BOLD, 12));
        add(nameLabel, constraints);

        constraints.gridx = 1;
        nameField = new JTextField(15);
        add(nameField, constraints);
    }

    private void setSurnameField(GridBagConstraints constraints, int gridx, int gridy, int gridwidth) {
        constraints.gridx = gridx;
        constraints.gridy = gridy;
        constraints.gridwidth = gridwidth;

        JLabel surnameLabel = new JLabel("Surname:");
        surnameLabel.setForeground(PRIMARY_BLUE);
        surnameLabel.setFont(new Font("Arial", Font.BOLD, 12));
        add(surnameLabel, constraints);

        constraints.gridx = 1;
        surnameField = new JTextField(15);
        add(surnameField, constraints);
    }

    private void setSpecialtyField(GridBagConstraints constraints, int gridx, int gridy, int gridwidth) {
        constraints.gridx = gridx;
        constraints.gridy = gridy;
        constraints.gridwidth = gridwidth;

        JLabel specialtyLabel = new JLabel("Specialty:");
        specialtyLabel.setForeground(PRIMARY_BLUE);
        specialtyLabel.setFont(new Font("Arial", Font.BOLD, 12));
        add(specialtyLabel, constraints);

        constraints.gridx = 1;
        specialtyComboBox = new JComboBox<>(Specialty.values());
        add(specialtyComboBox, constraints);
    }

    private void setGenderField(GridBagConstraints constraints, int gridx, int gridy, int gridwidth) {
        constraints.gridx = gridx;
        constraints.gridy = gridy;
        constraints.gridwidth = gridwidth;

        JLabel genderLabel = new JLabel("Gender:");
        genderLabel.setForeground(PRIMARY_BLUE);
        genderLabel.setFont(new Font("Arial", Font.BOLD, 12));
        add(genderLabel, constraints);

        constraints.gridx = 1;
        genderComboBox = new JComboBox<>(Gender.values());
        add(genderComboBox, constraints);
    }

    private void setNavigationButtons(GridBagConstraints constraints, int gridy) {
        constraints.gridx = 0;
        constraints.gridy = gridy;
        constraints.gridwidth = 2;

        JPanel buttonPanel = new JPanel(new GridLayout(1, 2, 10, 0));
        buttonPanel.setBackground(BG_COLOR);

        backButton = new JButton("Back");
        backButton.setBackground(new Color(120, 144, 156)); // Muted gray-blue for back
        backButton.setForeground(Color.WHITE);
        backButton.setOpaque(true);
        backButton.setBorderPainted(false);
        backButton.setFocusPainted(false);

        nextButton = new JButton("Next");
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
                    String name = nameField.getText().trim();
                    String surname = surnameField.getText().trim();
                    Gender gender = (Gender) genderComboBox.getSelectedItem();
                    Specialty specialty = (Specialty) specialtyComboBox.getSelectedItem();


                    if (name.isEmpty() || surname.isEmpty()) {
                        JOptionPane.showMessageDialog(DoctorRegistrationPersonalInfoPanel.this,
                                "Name and surname cannot be empty.",
                                "Validation Error",
                                JOptionPane.WARNING_MESSAGE);
                        return;
                    }

                    // TODO: Save personal data temporarily and navigate to Account panel
                    JOptionPane.showMessageDialog(DoctorRegistrationPersonalInfoPanel.this,
                            "Personal info saved! Registering account...");
                    doctorActions.registerDoctor(name, surname, specialty.name(), gender.name());
                    doctorActions.showLoginScreen(); // makes the doctor login after registering

                } else if (source == backButton) {
                    // Navigate back to the Login panel via the Navigator
                    doctorActions.showRegistrationAccountScreen();
                }
            }
        };

        nextButton.addActionListener(listener);
        backButton.addActionListener(listener);
    }
}
