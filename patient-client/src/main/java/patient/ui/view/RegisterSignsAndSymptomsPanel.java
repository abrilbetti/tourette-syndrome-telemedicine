package patient.ui.view;

import patient.ui.PatientActions;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * This class displays the questionnaire of Tourette's signs and symptoms and collects the patient's input.
 */
public class RegisterSignsAndSymptomsPanel extends JPanel {
    // Define the colors
    private final Color PRIMARY_BLUE = new Color(11, 60, 93);   // Deep navy
    private final Color ACCENT_BLUE = new Color(29, 138, 201);  // Bright teal-blue
    private final Color BG_COLOR = new Color(245, 247, 250);    // Soft gray-blue

    // Components of the panel
    private JButton backButton;

    private final PatientActions patientActions;

    public RegisterSignsAndSymptomsPanel(PatientActions patientActions) {
        this.patientActions = patientActions;
        setLayout(new BorderLayout(15, 15));
        setBackground(BG_COLOR);
        // We add an empty invisible margin around the edges of the panel with 15 pixel spacing from the top, bottom, left and right of the frame
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Create the main card container that holds everything
        JPanel containerCard = new JPanel(new BorderLayout(0, 15));
        containerCard.setBackground(Color.WHITE);
        containerCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 225, 230)),
                BorderFactory.createEmptyBorder(18, 15, 18, 15)
        ));


        // Set the header panel (logo + title + logout button)
        setHeaderPanel();

        setQuestionnaire();

        setBackButtonListener();
    }

    private void setHeaderPanel(){
        // Create a JLabel instance with the specified text and horizontal alignment
        JLabel titleLabel = new JLabel("REGISTER SIGNS AND SYMPTOMS", SwingConstants.CENTER);

        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(PRIMARY_BLUE);
        add(titleLabel, BorderLayout.NORTH); // equivalent to this.add(..) -> method inherited from JLabel: adds the JLabel component to our panel
    }

    private void setQuestionnaire(){
        // TODO TEMPORARY CONTENT
        JLabel informationLabel = new JLabel("The signs and symptoms questionnaire will appear here", SwingConstants.CENTER);
        add(informationLabel, BorderLayout.CENTER);
    }

    private void setBackButtonListener(){
        // Back button definition
        backButton = new JButton("Back");
        backButton.setFont(new Font("Arial", Font.BOLD, 14));
        backButton.setForeground(PRIMARY_BLUE);
        backButton.setBackground(Color.WHITE);
        backButton.setFocusPainted(false);
        backButton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 225, 230)),
                BorderFactory.createEmptyBorder(8, 20, 8, 20)
        ));
        add(backButton, BorderLayout.SOUTH);

        // Listener associated
        backButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                patientActions.showMainPanelPatient();
            }
        });
    }





}
