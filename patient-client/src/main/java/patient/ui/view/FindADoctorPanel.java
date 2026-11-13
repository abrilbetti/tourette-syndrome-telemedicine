package patient.ui.view;

import org.tourette.common.model.Doctor;
import patient.ui.PatientActions;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

public class FindADoctorPanel extends JPanel {
    private final Color PRIMARY_BLUE = new Color(11, 60, 93);   // Deep navy
    private final Color ACCENT_BLUE = new Color(29, 138, 201);  // Bright teal-blue
    private final Color BG_COLOR = new Color(245, 247, 250);    // Soft gray-blue
    private final Color CARD_BLUE = new Color(220, 252, 255);   // Light blue for doctor cards

    private JButton chooseDoctor;
    private JButton back;

    private PatientActions patientActions;
    private int selectedDoctorID = -1; // this variable will be used to check if the user has selected or not a doctor

    public FindADoctorPanel(List<Doctor> approvedDoctors, PatientActions patientActions) {
        this.patientActions = patientActions;

        setLayout(new BorderLayout(0, 15));
        setBackground(BG_COLOR);
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Create the main card container that holds everything
        JPanel containerCard = new JPanel(new BorderLayout(0, 15));
        containerCard.setBackground(Color.WHITE);
        containerCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 225, 230)),
                BorderFactory.createEmptyBorder(18, 15, 18, 15)
        ));

        // Set the header of the panel
        setHeaderPanel();

        // Set the doctors' list
        setDoctorListPanel(containerCard, approvedDoctors);

        // Set the buttons that go on the bottom
        setBottomButtons(containerCard);

        // Add containerCard to the main panel
        add(containerCard, BorderLayout.CENTER);

        // Set up the action listeners
        setUpListeners();
    }

    private void setHeaderPanel(){
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(Color.WHITE);
        headerPanel.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(220, 225, 230)),
                BorderFactory.createEmptyBorder(18, 15, 18, 15)));

        JLabel titleLabel = new JLabel("Find a Doctor", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titleLabel.setForeground(PRIMARY_BLUE);
        headerPanel.add(titleLabel, BorderLayout.CENTER);

        add(headerPanel, BorderLayout.NORTH);
    }

    private void setDoctorListPanel(JPanel card, List<Doctor> approvedDoctors){
        // Instruction label
        JLabel instructionLabel = new JLabel("Select a doctor from the list below of available doctors:");
        instructionLabel.setFont(new Font("Arial", Font.BOLD, 14));
        instructionLabel.setForeground(PRIMARY_BLUE);
        card.add(instructionLabel, BorderLayout.NORTH);

        // Set a scrollable list container using BoxLayout
        JPanel doctorListContentPanel = new JPanel();
        doctorListContentPanel.setLayout(new BoxLayout(doctorListContentPanel, BoxLayout.Y_AXIS));
        doctorListContentPanel.setBackground(Color.WHITE);

        ButtonGroup doctorGroup = new ButtonGroup();
        // we create a ButtonGroup object to link a group of buttons (each doctor) together so that only 1 button in the group can be selected at a time

        // TODO: I AM CREATING DOCTOR OBJECTS in PatientController SO WE CAN TEST THE GUI BUT WHEN WE HAVE A WORKING DB WE NEED TO REMOVE THE LINES BELOW
        if(approvedDoctors != null && !approvedDoctors.isEmpty()){
            for(Doctor doctor : approvedDoctors){
                JPanel doctorPanel = new JPanel(new BorderLayout());
                doctorPanel.setBackground(CARD_BLUE);
                doctorPanel.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(220, 225, 230)),
                        BorderFactory.createEmptyBorder(10, 15, 10, 15)));
                doctorPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 65));
                // we set a constant height so every doctor has the same height (to avoid them from collapsing or expanding)

                JPanel detailsPanel = new JPanel(new GridLayout(2, 1, 0, 2));
                detailsPanel.setBackground(CARD_BLUE);

                JLabel nameLabel = new JLabel("Dr. "+ doctor.getName() + " " + doctor.getSurname());
                nameLabel.setFont(new Font("Arial", Font.BOLD, 13));
                nameLabel.setForeground(PRIMARY_BLUE);

                JLabel infoSubLabel = new JLabel("Specialty: " + doctor.getDoctorSpecialty() + "  |  Email: " + doctor.getEmail());
                infoSubLabel.setFont(new Font("Arial", Font.PLAIN, 12));
                infoSubLabel.setForeground(new Color(80, 90, 100));

                detailsPanel.add(nameLabel);
                detailsPanel.add(infoSubLabel);
                doctorPanel.add(detailsPanel, BorderLayout.CENTER);

                JRadioButton selectDoctor = new JRadioButton("Select Doctor");
                selectDoctor.setBackground(CARD_BLUE);
                selectDoctor.setFont(new Font("Arial", Font.BOLD, 13));
                selectDoctor.setForeground(PRIMARY_BLUE);

                // When a doctor is selected, we store the selected doctor's ID
                setUpDoctorSelectionListener(doctor, selectDoctor);
                doctorGroup.add(selectDoctor);

                doctorPanel.add(selectDoctor, BorderLayout.EAST);

                doctorListContentPanel.add(doctorPanel);
                doctorListContentPanel.add(Box.createVerticalStrut(10)); // space between each doctor
            }
        } else{
            JLabel emptyLabel = new JLabel("No available doctors found");
            emptyLabel.setFont(new Font("Arial", Font.BOLD, 13));
            emptyLabel.setForeground(Color.GRAY);
            doctorListContentPanel.add(emptyLabel);
        }

        // we wrap the list container in a JScrollPane so it can scroll
        JScrollPane scrollPane = new JScrollPane(doctorListContentPanel);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        card.add(scrollPane, BorderLayout.CENTER);
    }

    private void setUpDoctorSelectionListener(Doctor doctor, JRadioButton selectDoctor) {
        ActionListener listener = new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int actualSelectedDoctorID = doctor.getDoctorID();
                selectedDoctorID = actualSelectedDoctorID;
            }
        };
        selectDoctor.addActionListener(listener);
    }

    private void setBottomButtons(JPanel card){
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        buttonPanel.setBackground(Color.WHITE);

        // Back button
        back = new JButton("Back");
        back.setFont(new Font("Arial", Font.BOLD, 14));
        back.setForeground(PRIMARY_BLUE);
        back.setBackground(Color.WHITE);
        back.setFocusPainted(false);
        back.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(220, 225, 230)),
                BorderFactory.createEmptyBorder(8, 20, 8, 20)));
        buttonPanel.add(back);

        // Choose doctor button
        chooseDoctor = new JButton("Choose Doctor");
        chooseDoctor.setFont(new Font("Arial", Font.BOLD, 14));
        chooseDoctor.setForeground(PRIMARY_BLUE);
        chooseDoctor.setBackground(CARD_BLUE);
        chooseDoctor.setFocusPainted(false);
        chooseDoctor.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(220, 225, 230)),
                BorderFactory.createEmptyBorder(9, 20, 9, 20)));
        buttonPanel.add(chooseDoctor);

        card.add(buttonPanel, BorderLayout.SOUTH);
    }

    private void setUpListeners() {
        ActionListener listener = new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                Object source = e.getSource();

                if (source == chooseDoctor) {
                    if(selectedDoctorID != -1){
                        patientActions.assignDoctorToPatient(selectedDoctorID);
                        JOptionPane.showMessageDialog(
                                FindADoctorPanel.this,
                                "Doctor assigned successfully!",
                                "Success",
                                JOptionPane.INFORMATION_MESSAGE
                        );
                        patientActions.showMainPanelPatient();
                    } else{
                        // If the patient has not chosen any doctor and tries to click "Save doctor", a warning message pops up
                        JOptionPane.showMessageDialog(
                                FindADoctorPanel.this,
                                "Please select a doctor from the list first.",
                                "No Selection",
                                JOptionPane.WARNING_MESSAGE
                        );
                    }
                } else if (source == back) {
                    // Redirect to disconnect method
                    patientActions.showMainPanelPatient();
                }
            }
        };

        back.addActionListener(listener);
        chooseDoctor.addActionListener(listener);
    }
}
