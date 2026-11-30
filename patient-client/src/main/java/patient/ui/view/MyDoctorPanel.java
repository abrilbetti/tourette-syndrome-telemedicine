package patient.ui.view;

import patient.model.Doctor;
import patient.ui.PatientActions;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class MyDoctorPanel extends JPanel {
    private final Color PRIMARY_BLUE = new Color(11, 60, 93);   // Deep navy
    private final Color ACCENT_BLUE = new Color(29, 138, 201);  // Bright teal-blue
    private final Color BG_COLOR = new Color(245, 247, 250);    // Soft gray-blue
    private final Color CARD_BLUE = new Color(220, 252, 255);   // Light blue for doctor details

    // Buttons
    private JButton changeDoctor;
    private JButton back;

    private PatientActions patientActions;
    private Doctor assignedDoctor;

    public MyDoctorPanel(Doctor assignedDoctor, PatientActions patientActions) {
        this.assignedDoctor = assignedDoctor;
        this.patientActions = patientActions;

        setLayout(new BorderLayout(0, 15));
        setBackground(BG_COLOR);
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Create the main card container
        JPanel containerCard = new JPanel(new BorderLayout(0,15));
        containerCard.setBackground(Color.WHITE);
        containerCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 225, 230)),
                BorderFactory.createEmptyBorder(18, 15, 18, 15)
        ));


        // Set the header of the panel
        setHeaderPanel();

        // Set a split workspace since the doctor's info will go on the left and the contact panel on the right
        setWorkspacePanel(containerCard);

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

        JLabel titleLabel = new JLabel("My Doctor", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titleLabel.setForeground(PRIMARY_BLUE);
        headerPanel.add(titleLabel, BorderLayout.CENTER);

        add(headerPanel, BorderLayout.NORTH);
    }

    private void setWorkspacePanel(JPanel card){
        JPanel splitWorkspace = new JPanel(new GridLayout(1, 2, 15, 0));
        splitWorkspace.setBackground(Color.WHITE);

        // We set the left side
        JPanel leftPanel = new JPanel(new BorderLayout(0, 10));
        leftPanel.setBackground(Color.WHITE);

        JLabel instructionLabel = new JLabel("Assigned Doctor Information");
        instructionLabel.setFont(new Font("Arial", Font.BOLD, 14));
        instructionLabel.setForeground(PRIMARY_BLUE);
        card.add(instructionLabel, BorderLayout.NORTH);

        JPanel detailsCard = new JPanel(new BorderLayout());
        detailsCard.setBackground(CARD_BLUE);
        detailsCard.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(200, 230, 240)),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)));

        JPanel infoContentPanel = new JPanel(new GridLayout(4, 1, 0, 8));
        infoContentPanel.setBackground(CARD_BLUE);

        // We check that there is indeed a doctor assigned to the patient
        if(assignedDoctor != null){
            // We generate 1 label per each field of the doctor
            JLabel nameLabel = new JLabel("Dr. "+ assignedDoctor.getName() + " " + assignedDoctor.getSurname());
            nameLabel.setFont(new Font("Arial", Font.BOLD, 16));
            nameLabel.setForeground(PRIMARY_BLUE);

            JLabel specialtyLabel = new JLabel("Specialty: " + assignedDoctor.getDoctorSpecialty());
            specialtyLabel.setFont(new Font("Arial", Font.PLAIN, 14));
            specialtyLabel.setForeground(PRIMARY_BLUE);

            JLabel emailLabel = new JLabel("Email: " + assignedDoctor.getEmail());
            emailLabel.setFont(new Font("Arial", Font.PLAIN, 14));
            emailLabel.setForeground(PRIMARY_BLUE);

            JLabel genderLabel = new JLabel("Gender: " + assignedDoctor.getGender());
            genderLabel.setFont(new Font("Arial", Font.PLAIN, 14));
            genderLabel.setForeground(PRIMARY_BLUE);

            infoContentPanel.add(nameLabel);
            infoContentPanel.add(specialtyLabel);
            infoContentPanel.add(emailLabel);
            infoContentPanel.add(genderLabel);
        } else{
            JLabel noDocLabel = new JLabel("No doctor currently assigned. Redirecting to 'Find a Doctor'");
            noDocLabel.setFont(new Font("Arial", Font.ITALIC, 14));
            noDocLabel.setForeground(Color.GRAY);
            infoContentPanel.add(noDocLabel);
            patientActions.retrieveAvailableDoctorSearch();
        }
        detailsCard.add(infoContentPanel, BorderLayout.CENTER);
        leftPanel.add(detailsCard, BorderLayout.CENTER);
        splitWorkspace.add(leftPanel);

        // We set the right side: what the doctor does with the data of the patient.
        // NOTE: there is no chat with the doctor in TicTrack (the server has no messages), so we show the email address
        //of the doctor instead of a message form that would not send anything
        JPanel rightPanel = new JPanel(new BorderLayout(0, 10));
        rightPanel.setBackground(Color.WHITE);

        JLabel followUpTitle = new JLabel("How your doctor follows you");
        followUpTitle.setFont(new Font("Arial", Font.BOLD, 14));
        followUpTitle.setForeground(PRIMARY_BLUE);
        rightPanel.add(followUpTitle, BorderLayout.NORTH);

        String doctorName = (assignedDoctor != null) ? "Dr. " + assignedDoctor.getSurname() : "Your doctor";
        String doctorEmail = (assignedDoctor != null) ? assignedDoctor.getEmail() : "-";
        JLabel followUpText = new JLabel("<html>"
                + "<p>" + doctorName + " receives the signs and symptoms questionnaires and the ECG/EMG recordings "
                + "that you send from TicTrack.</p><br>"
                + "<p>Your doctor reviews them and writes comments in your clinical record at the hospital.</p><br>"
                + "<p>If you need to contact your doctor, please write to:<br><b>" + doctorEmail + "</b></p>"
                + "</html>");
        followUpText.setFont(new Font("Arial", Font.PLAIN, 13));
        followUpText.setForeground(PRIMARY_BLUE);
        followUpText.setVerticalAlignment(SwingConstants.TOP);

        JPanel followUpCard = new JPanel(new BorderLayout());
        followUpCard.setBackground(Color.WHITE);
        followUpCard.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(200, 225, 230)),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)));
        followUpCard.add(followUpText, BorderLayout.CENTER);
        rightPanel.add(followUpCard, BorderLayout.CENTER);

        splitWorkspace.add(rightPanel);

        card.add(splitWorkspace, BorderLayout.CENTER);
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
        changeDoctor = new JButton("Change Doctor");
        changeDoctor.setFont(new Font("Arial", Font.BOLD, 14));
        changeDoctor.setForeground(PRIMARY_BLUE);
        changeDoctor.setBackground(CARD_BLUE);
        changeDoctor.setFocusPainted(false);
        changeDoctor.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(220, 225, 230)),
                BorderFactory.createEmptyBorder(8, 20, 8, 20)));
        buttonPanel.add(changeDoctor);

        card.add(buttonPanel, BorderLayout.SOUTH);
    }

    private void setUpListeners() {
        ActionListener listener = new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                Object source = e.getSource();

                if (source == changeDoctor) {
                    patientActions.retrieveAvailableDoctorSearch();
                } else if (source == back) {
                    // Redirect to disconnect method
                    patientActions.showPatientMainPanel();
                } else if (source == back) {
                    // Redirect to disconnect method
                    patientActions.showPatientMainPanel();
                }
            }
        };
            }
        };

        back.addActionListener(listener);
        changeDoctor.addActionListener(listener);
    }
}
