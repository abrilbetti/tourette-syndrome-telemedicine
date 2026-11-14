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

    // Buttons to enable navigation in the panel
    private JButton backButton;
    private JButton submitButton;

    // Check boxes for tic activity
    private JCheckBox motorTicsCheckBox;
    private JCheckBox vocalTicsCheckBox;
    private JRadioButton[] ticSeverityLevelButtons; // this array will contain the 5 buttons for the scale from 1 to 5

    // Check boxes for physical symptoms
    private JCheckBox muscleTensionCheckBox;
    private JCheckBox premonitoryUrgeCheckBox;

    // Radio buttons for contextual factors
    private JRadioButton[] stressLevelButtons; // this array will contain the 5 buttons for the scale from 1 to 5
    private JRadioButton[] fatigueLevelButtons;
    private JRadioButton[] interferenceLevelButtons; // level of interference with daily activities

    private final PatientActions patientActions;

    public RegisterSignsAndSymptomsPanel(PatientActions patientActions) {
        this.patientActions = patientActions;
        setLayout(new BorderLayout(15, 15));
        setBackground(BG_COLOR);
        // We add an empty invisible margin around the edges of the panel with 15 pixel spacing from the top, bottom, left and right of the frame
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

//        // Create the main card container that holds everything
//        JPanel containerCard = new JPanel(new BorderLayout(0, 15));
//        containerCard.setBackground(Color.WHITE);
//        containerCard.setBorder(BorderFactory.createCompoundBorder(
//                BorderFactory.createLineBorder(new Color(220, 225, 230)),
//                BorderFactory.createEmptyBorder(18, 15, 18, 15)
//        ));


        // Set the header panel (logo + title + logout button)
        setHeaderPanel();

        setQuestionnaire();

        setBottomButtonsListeners();
    }

    private void setHeaderPanel(){
        // Create a JLabel instance with the specified text and horizontal alignment
        JLabel titleLabel = new JLabel("REGISTER SIGNS AND SYMPTOMS", SwingConstants.CENTER);

        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(PRIMARY_BLUE);
        add(titleLabel, BorderLayout.NORTH); // equivalent to this.add(..): adds the JLabel component to our RegisterSignsAndSymptomsPanel
    }

    private void setQuestionnaire(){
        // Main questionnaire panel
        // NOTE: each time we create a panel, set layout and background color
        JPanel questionnairePanel = new JPanel(new GridLayout(1,2,30,0));
        questionnairePanel.setBackground(Color.WHITE);
        questionnairePanel.setBorder(BorderFactory.createEmptyBorder(25,25,25,25));

        /// LEFT COLUMN
        JPanel leftPanel = new JPanel();
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setBackground(Color.WHITE);

        // Tic activity
        // NOTE: each time we create a label, set the font style
        JLabel ticActivityLabel = new JLabel("Tic activity");
        ticActivityLabel.setFont(new Font("Arial", Font.BOLD, 18));
        leftPanel.add(ticActivityLabel);

        motorTicsCheckBox = new JCheckBox("Motor tics");
        vocalTicsCheckBox = new JCheckBox("Vocal tics");
        leftPanel.add(motorTicsCheckBox);
        leftPanel.add(vocalTicsCheckBox);

        leftPanel.add(Box.createVerticalStrut(15));

        JLabel ticSeverityLabel = new JLabel("Tic severity (1-5)");
        leftPanel.add(ticSeverityLabel); // add the label to the panel
        ticSeverityLevelButtons = createRatingScaleOneToFive(leftPanel);

        leftPanel.add(Box.createVerticalStrut(25));

        // Physical symptoms
        JLabel physicalSymptomsLabel = new JLabel("Physical symptoms");
        physicalSymptomsLabel.setFont(new Font("Arial", Font.BOLD, 18));
        leftPanel.add(physicalSymptomsLabel);

        muscleTensionCheckBox = new JCheckBox("Muscle tension / stiffness");
        premonitoryUrgeCheckBox = new JCheckBox("Premonitory urge");
        leftPanel.add(muscleTensionCheckBox);
        leftPanel.add(premonitoryUrgeCheckBox);

        /// RIGHT COLUMN
        JPanel rightPanel = new JPanel();
        rightPanel.setLayout(new BoxLayout(rightPanel, BoxLayout.Y_AXIS));
        rightPanel.setBackground(Color.WHITE);

        // Contextual factors
        JLabel contextualFactorsLabel = new JLabel("Contextual factors");
        contextualFactorsLabel.setFont(new Font("Arial", Font.BOLD, 18));
        rightPanel.add(contextualFactorsLabel);

        rightPanel.add(Box.createVerticalStrut(15));

        JLabel stressLevelLabel = new JLabel("Stress level (1–5):");
        rightPanel.add(stressLevelLabel);
        stressLevelButtons = createRatingScaleOneToFive(rightPanel);

        rightPanel.add(Box.createVerticalStrut(20));

        JLabel fatigueLevelLabel = new JLabel("Fatigue level (1-5): ");
        rightPanel.add(fatigueLevelLabel);
        fatigueLevelButtons = createRatingScaleOneToFive(rightPanel);

        rightPanel.add(Box.createVerticalStrut(20));

        JLabel interferenceLevelLabel = new JLabel("Level of interference with daily activities (1-5):");
        rightPanel.add(interferenceLevelLabel);
        interferenceLevelButtons = createRatingScaleOneToFive(rightPanel);

        /// ADD BOTH COLUMNS
        questionnairePanel.add(leftPanel);
        questionnairePanel.add(rightPanel);
        add(questionnairePanel, BorderLayout.CENTER); // equivalent to this.add(): adds the questionnaire panel to our
        //RegisterSignsAndSymptomsPanel
    }

    private void setBottomButtonsListeners(){
        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        buttonsPanel.setBackground(BG_COLOR);
        add(buttonsPanel, BorderLayout.SOUTH);

        /// Back button definition
        backButton = new JButton("Back");
        backButton.setFont(new Font("Arial", Font.BOLD, 14));
        backButton.setForeground(PRIMARY_BLUE);
        backButton.setBackground(Color.WHITE);
        //backButton.setFocusPainted(false);
        backButton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 225, 230)),
                BorderFactory.createEmptyBorder(8, 20, 8, 20)
        ));
        buttonsPanel.add(backButton);

        /// Submit button definition
        submitButton = new JButton("Submit");
        submitButton.setFont(new Font("Arial", Font.BOLD, 14));
        submitButton.setForeground(Color.WHITE);
        submitButton.setBackground(ACCENT_BLUE);
        submitButton.setFocusPainted(false);
        submitButton.setOpaque(true);
        submitButton.setBorderPainted(false);
        submitButton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 225, 230)),
                BorderFactory.createEmptyBorder(8, 20, 8, 20)
        ));
        buttonsPanel.add(submitButton);

        // Listener associated
        backButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                patientActions.showMainPanelPatient();
            }
        });


        // Listener associated
        // TODO IMPLEMENT SUBMIT BUTTON FUNCTIONALITY LATER (SUBMIT QUESTIONNAIRE TO THE SERVER)
    }

    /**
     * Reusable method for the 1 to 5 scales
     * @param parentPanel
     * @return
     */
    private JRadioButton[] createRatingScaleOneToFive(JPanel parentPanel){
        // NOTE: each time we create a panel, set layout and background color
        JPanel scalePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        scalePanel.setBackground(Color.WHITE);

        ButtonGroup buttonGroup = new ButtonGroup();
        JRadioButton[] buttons = new JRadioButton[5];

        for(int i=0; i<5; i++){
            JRadioButton button = new JRadioButton(String.valueOf(i+1));
            button.setBackground(Color.WHITE);
            buttonGroup.add(button);
            // NOTE: we use ButtonGroup because it ensures that the patient can select only one value for each scale.
            // Because we create a new ButtonGroup every time createRatingScaleOneToFive() is called, each scale is independent.
            // Therefore, selecting stress level 3 won't affect fatigue level 4
            scalePanel.add(button);

            buttons[i] = button;
        }
        parentPanel.add(scalePanel);
        return buttons;
    }





}
