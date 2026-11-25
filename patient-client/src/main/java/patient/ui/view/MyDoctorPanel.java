package patient.ui.view;

import org.tourette.common.model.Doctor;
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
    private JButton sendMessage;

    // Text fields for the "Contact My Doctor" panel
    private JTextField subjectField;
    private JTextArea messageTextArea;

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

        // We set the right side
        JPanel rightPanel = new JPanel(new BorderLayout(0, 10));
        rightPanel.setBackground(Color.WHITE);

        JLabel contactTitle = new JLabel("Contact Dr. " + assignedDoctor.getName() + " " + assignedDoctor.getSurname());
        contactTitle.setFont(new Font("Arial", Font.BOLD, 14));
        contactTitle.setForeground(PRIMARY_BLUE);
        rightPanel.add(contactTitle, BorderLayout.NORTH);

        JPanel formCard = new JPanel();
        formCard.setLayout(new BoxLayout(formCard, BoxLayout.Y_AXIS));
        formCard.setBackground(Color.WHITE);
        formCard.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(200, 225, 230)),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)));


        // Subject of message Input
        JLabel subjectLabel = new JLabel("Subject: ");
        subjectLabel.setFont(new Font("Arial", Font.BOLD, 12));
        subjectLabel.setForeground(PRIMARY_BLUE);
        formCard.add(subjectLabel);
        formCard.add(Box.createVerticalStrut(4));

        subjectField = new JTextField();
        subjectField.setFont(new Font("Arial", Font.PLAIN, 12));
        subjectField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        subjectField.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(200, 205, 210)),
                BorderFactory.createEmptyBorder(4, 6, 4, 6)));
        formCard.add(subjectField);
        formCard.add(Box.createVerticalStrut(10));


        // Message Input
        JLabel messageLabel = new JLabel("Message: ");
        messageLabel.setFont(new Font("Arial", Font.BOLD, 12));
        messageLabel.setForeground(PRIMARY_BLUE);
        formCard.add(messageLabel);
        formCard.add(Box.createVerticalStrut(4));

        messageTextArea = new JTextArea();
        messageTextArea.setFont(new Font("Arial", Font.PLAIN, 12));
        messageTextArea.setLineWrap(true);
        messageTextArea.setWrapStyleWord(true);

        JScrollPane messageScrollPane = new JScrollPane(messageTextArea);
        messageScrollPane.setBorder(BorderFactory.createLineBorder(new Color(200, 205, 210)));
        formCard.add(messageScrollPane);
        formCard.add(Box.createVerticalStrut(12));


        // Send button within the contact panel
        sendMessage = new JButton("Send");
        sendMessage.setFont(new Font("Arial", Font.BOLD, 13));
        sendMessage.setForeground(Color.WHITE);
        sendMessage.setBackground(ACCENT_BLUE);
        sendMessage.setFocusPainted(false);
        sendMessage.setOpaque(true);
        sendMessage.setBorderPainted(false);
        sendMessage.setAlignmentX(Component.RIGHT_ALIGNMENT);

        JPanel sendButtonWrapper = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        sendButtonWrapper.setBackground(Color.WHITE);
        sendButtonWrapper.add(sendMessage);
        formCard.add(sendButtonWrapper);

        rightPanel.add(formCard, BorderLayout.CENTER);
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
                    patientActions.showMainPanelPatient();
                } else if (source == sendMessage) {
                    String subject = subjectField.getText().trim();
                    String message = messageTextArea.getText().trim();

                    if (subject.isEmpty() || message.isEmpty()) {
                        JOptionPane.showMessageDialog(
                                MyDoctorPanel.this,
                                "Please fill in both the subject and message fields.",
                                "Missing Fields",
                                JOptionPane.WARNING_MESSAGE
                        );
                    } else {
                        // TODO: Send message to doctor through the server
                        JOptionPane.showMessageDialog(
                                MyDoctorPanel.this,
                                "Your message has been sent successfully to Dr. " + (assignedDoctor != null ? assignedDoctor.getName() : "Doctor") + "!",
                                "Message Sent",
                                JOptionPane.INFORMATION_MESSAGE
                        );
                        // Clear fields after sending
                        subjectField.setText("");
                        messageTextArea.setText("");

                        patientActions.showMainPanelPatient();
                    }
                }
            }
        };

        back.addActionListener(listener);
        changeDoctor.addActionListener(listener);
        sendMessage.addActionListener(listener);
    }
}
