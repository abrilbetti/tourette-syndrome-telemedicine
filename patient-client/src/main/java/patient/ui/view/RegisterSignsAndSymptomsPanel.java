package patient.ui.view;

import patient.model.Patient;
import patient.model.SignsAndSymptoms;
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
    private JButton nextButton;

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
    private final Patient patient;

    public RegisterSignsAndSymptomsPanel(Patient patient, PatientActions patientActions) {
        this.patientActions = patientActions;
        this.patient = patient;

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
        JLabel titleLabel = new JLabel("What signs and symptoms have you had today?", SwingConstants.CENTER);

        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(PRIMARY_BLUE);
        add(titleLabel, BorderLayout.NORTH); // equivalent to this.add(..): adds the JLabel component to our RegisterSignsAndSymptomsPanel
    }

    private void setQuestionnaire(){
        // Main frame
        JPanel centeredContainer = new JPanel(new GridBagLayout());
        centeredContainer.setBackground(Color.WHITE);

        // Main questionnaire panel
        // NOTE: each time we create a panel, set layout and background color
        JPanel questionnairePanel = new JPanel(new GridLayout(1,2,30,0));
        questionnairePanel.setBackground(Color.WHITE);

        // Give the questionnaire a controlled width
        questionnairePanel.setPreferredSize(new Dimension(1100, 500));

        // Create 3 framed sections
        JPanel ticActivityPanel = createFramedSection();
        JPanel physicalSymptomsPanel = createFramedSection();
        JPanel contextualFactorsPanel = createFramedSection();

        /// LEFT COLUMN
        JPanel leftPanel = new JPanel();
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setBackground(Color.WHITE);

        // Tic activity
        // NOTE: each time we create a label, set the font style
        JLabel ticActivityLabel = new JLabel("> Tic activity");
        ticActivityLabel.setFont(new Font("Arial", Font.BOLD, 18));
        ticActivityLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        ticActivityPanel.add(ticActivityLabel);

        ticActivityPanel.add(Box.createVerticalStrut(10));

        motorTicsCheckBox = new JCheckBox("Motor tics");
        motorTicsCheckBox.setFont(new Font("Arial", Font.PLAIN, 16));
        motorTicsCheckBox.setBackground(Color.WHITE);
        motorTicsCheckBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        ticActivityPanel.add(motorTicsCheckBox);

        vocalTicsCheckBox = new JCheckBox("Vocal tics");
        vocalTicsCheckBox.setFont(new Font("Arial", Font.PLAIN, 16));
        vocalTicsCheckBox.setBackground(Color.WHITE);
        vocalTicsCheckBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        ticActivityPanel.add(vocalTicsCheckBox);

        ticActivityPanel.add(Box.createVerticalStrut(15));

        JLabel ticSeverityLabel = new JLabel("Tic severity (1-5):");
        ticSeverityLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        ticSeverityLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        ticActivityPanel.add(ticSeverityLabel); // add the label to the panel

        ticSeverityLevelButtons = createRatingScaleOneToFive(ticActivityPanel);


        // Physical symptoms
        JLabel physicalSymptomsLabel = new JLabel("> Physical symptoms");
        physicalSymptomsLabel.setFont(new Font("Arial", Font.BOLD, 18));
        physicalSymptomsLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        physicalSymptomsPanel.add(physicalSymptomsLabel);

        physicalSymptomsPanel.add(Box.createVerticalStrut(10));

        muscleTensionCheckBox = new JCheckBox("Muscle tension / stiffness");
        muscleTensionCheckBox.setFont(new Font("Arial", Font.PLAIN, 16));
        muscleTensionCheckBox.setBackground(Color.WHITE);
        muscleTensionCheckBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        physicalSymptomsPanel.add(muscleTensionCheckBox);
        premonitoryUrgeCheckBox = new JCheckBox("Premonitory urge");
        premonitoryUrgeCheckBox.setFont(new Font("Arial", Font.PLAIN, 16));
        premonitoryUrgeCheckBox.setBackground(Color.WHITE);
        premonitoryUrgeCheckBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        physicalSymptomsPanel.add(premonitoryUrgeCheckBox);

        /// RIGHT COLUMN
        JPanel rightPanel = new JPanel();
        rightPanel.setLayout(new BoxLayout(rightPanel, BoxLayout.Y_AXIS));
        rightPanel.setBackground(Color.WHITE);

        // Contextual factors
        JLabel contextualFactorsLabel = new JLabel("> Contextual factors");
        contextualFactorsLabel.setFont(new Font("Arial", Font.BOLD, 18));
        contextualFactorsPanel.add(contextualFactorsLabel);

        contextualFactorsPanel.add(Box.createVerticalStrut(20));

        JLabel stressLevelLabel = new JLabel("Stress level (1-5):");
        stressLevelLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        stressLevelLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        contextualFactorsPanel.add(stressLevelLabel);
        stressLevelButtons = createRatingScaleOneToFive(contextualFactorsPanel);

        contextualFactorsPanel.add(Box.createVerticalStrut(25));

        JLabel fatigueLevelLabel = new JLabel("Fatigue level (1-5): ");
        fatigueLevelLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        fatigueLevelLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        contextualFactorsPanel.add(fatigueLevelLabel);
        fatigueLevelButtons = createRatingScaleOneToFive(contextualFactorsPanel);

        contextualFactorsPanel.add(Box.createVerticalStrut(25));

        JLabel interferenceLevelLabel = new JLabel("Level of interference with daily activities (1-5):");
        interferenceLevelLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        interferenceLevelLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        contextualFactorsPanel.add(interferenceLevelLabel);
        interferenceLevelButtons = createRatingScaleOneToFive(contextualFactorsPanel);

        /// ASSEMBLE LEFT COLUMN
        // Align both frames to the left
        ticActivityPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        physicalSymptomsPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Prevent the frames from stretching vertically
        ticActivityPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, ticActivityPanel.getPreferredSize().height));

        physicalSymptomsPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, physicalSymptomsPanel.getPreferredSize().height));

        // Add the two framed sections to the left column
        leftPanel.add(ticActivityPanel);
        leftPanel.add(Box.createVerticalStrut(20));
        leftPanel.add(physicalSymptomsPanel);

        /// ASSEMBLE RIGHT COLUMN
        contextualFactorsPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        // Make the contextual factors frame as tall as both left frames combined
        int totalLeftHeight = ticActivityPanel.getPreferredSize().height + 20 + physicalSymptomsPanel.getPreferredSize().height;
        contextualFactorsPanel.setPreferredSize(new Dimension(contextualFactorsPanel.getPreferredSize().width, totalLeftHeight));
        contextualFactorsPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, totalLeftHeight));
        rightPanel.add(contextualFactorsPanel);

        /// ASSEMBLE QUESTIONNAIRE
        // Add the two columns
        questionnairePanel.add(leftPanel);
        questionnairePanel.add(rightPanel);

        // Center the questionnaire inside the available space
        centeredContainer.add(questionnairePanel);

        // Add the centered container to the main screen
        add(centeredContainer, BorderLayout.CENTER);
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
        backButton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 225, 230)),
                BorderFactory.createEmptyBorder(8, 20, 8, 20)));
        buttonsPanel.add(backButton);

        // Listener associated
        backButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                patientActions.showPatientMainPanel();
            }
        });

        /// Next button definition
        nextButton = new JButton("Next");
        nextButton.setFont(new Font("Arial", Font.BOLD, 14));
        nextButton.setForeground(Color.WHITE);
        nextButton.setBackground(ACCENT_BLUE);
        nextButton.setFocusPainted(false);
        nextButton.setOpaque(true);
        nextButton.setBorderPainted(false);
        nextButton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 225, 230)),
                BorderFactory.createEmptyBorder(8, 20, 8, 20)
        ));
        buttonsPanel.add(nextButton);

        // Listener associated
        nextButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // Validate the questionnaire
                if(!isQuestionnaireValid()){
                    return; // remain in the current panel
                }

                // Collect the patient's answers
                SignsAndSymptoms signsAndSymptomsQuestionnaire = collectQuestionnaireAnswers();

                // Send the questionnaire to the hospital server. When the server has saved it, the controller shows the
                //signal selection panel (the questionnaire is sent BEFORE the physiological signal acquisition)
                patientActions.registerSignsAndSymptoms(signsAndSymptomsQuestionnaire);
            }
        });

    }

    /**
     * Reusable method for the 1 to 5 scales
     * @param parentPanel
     * @return
     */
    private JRadioButton[] createRatingScaleOneToFive(JPanel parentPanel){
        // NOTE: each time we create a panel, set layout and background color
        // Main panel containing the buttons and Low/High labels
        JPanel scalePanel = new JPanel(new BorderLayout(0,0));
        scalePanel.setBackground(Color.WHITE);
        scalePanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        // We keep the rating scale from 1 to 5 compact
        scalePanel.setPreferredSize(new Dimension(350, 45));
        scalePanel.setMaximumSize(new Dimension(350, 45));

        // Panel containing the 5 radio buttons
        JPanel buttonsPanel = new JPanel(new GridLayout(1, 5, 10, 0));
        buttonsPanel.setBackground(Color.WHITE);

        ButtonGroup buttonGroup = new ButtonGroup();
        JRadioButton[] buttons = new JRadioButton[5];

        for(int i=0; i<5; i++){
            JRadioButton button = new JRadioButton(String.valueOf(i+1));
            button.setFont(new Font("Arial", Font.PLAIN, 16));
            button.setBackground(Color.WHITE);
            buttonGroup.add(button);
            // NOTE: we use ButtonGroup because it ensures that the patient can select only one value for each scale.
            // Because we create a new ButtonGroup every time createRatingScaleOneToFive() is called, each scale is independent.
            // Therefore, selecting stress level 3 won't affect fatigue level 4
            buttonsPanel.add(button);

            buttons[i] = button;
        }

        // Add "Low" and "High" labels
        JPanel labelsPanel = new JPanel(new GridLayout(1, 5, 10, 0));
        labelsPanel.setBackground(Color.WHITE);

        for (int i = 0; i < 5; i++) {
            JLabel label;

            if (i == 0) {
                label = new JLabel("Low");
            } else if (i == 4) {
                label = new JLabel("High");
            } else {
                label = new JLabel("");
            }

            label.setFont(new Font("Arial", Font.PLAIN, 13));
            label.setForeground(Color.GRAY);

            labelsPanel.add(label);
        }

        // Add both panels to the main scale panel
        scalePanel.add(buttonsPanel, BorderLayout.NORTH);
        scalePanel.add(labelsPanel, BorderLayout.SOUTH);

        parentPanel.add(scalePanel);
        return buttons;
    }

    /**
     * Creates a white panel with a light border and internal margins
     * @return
     */
    private JPanel createFramedSection() {
        JPanel sectionPanel = new JPanel();
        sectionPanel.setLayout(new BoxLayout(sectionPanel, BoxLayout.Y_AXIS));
        sectionPanel.setBackground(Color.WHITE);

        sectionPanel.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(210, 220, 230),
                        1), BorderFactory.createEmptyBorder(20, 25, 20, 25)));
        return sectionPanel;
    }

    /**
     * Method to retrieve the selected rating from the rating scale buttons.
     * @param buttons array containing the 5 buttons for the scale from 1 to 5
     * @return a value between 1-5 representing the selected rating button. 0 if no rating button was marked
     */
    private int getSelectedRating(JRadioButton[] buttons){
        for(int i=0; i<buttons.length; i++){
            if(buttons[i].isSelected()){ // Rating scale button selected. NOTE: isSelected() is a method provided by Java Swing
                return i+1; // +1 because the button numbers in the application go from 1 to 5, but in the code they go from 0 to 4
            }
        }
        return 0; // No rating scale button selected. We use 0 to identify an unanswered question
    }

    /**
     * Method to check if the four rating scales of the questionnaire are checked.
     * @return false if there is at least one scale unmarked. Otherwise, return true
     */
    private boolean isQuestionnaireValid(){
       if(getSelectedRating(ticSeverityLevelButtons) == 0 || getSelectedRating(stressLevelButtons) == 0 ||
               getSelectedRating(fatigueLevelButtons) == 0 || getSelectedRating(interferenceLevelButtons) == 0){
           JOptionPane.showMessageDialog(this, "Please select a rating from 1 to 5 for all four scales",
                   "Incomplete Questionnaire", JOptionPane.WARNING_MESSAGE);
           return false;
        }
       return true;
    }

    private SignsAndSymptoms collectQuestionnaireAnswers(){
        SignsAndSymptoms signsAndSymptomsQuestionnaire= new SignsAndSymptoms(patient.getPatientID(), motorTicsCheckBox.isSelected(), vocalTicsCheckBox.isSelected(), getSelectedRating(ticSeverityLevelButtons),
                muscleTensionCheckBox.isSelected(), premonitoryUrgeCheckBox.isSelected(), getSelectedRating(stressLevelButtons),
                getSelectedRating(fatigueLevelButtons), getSelectedRating(interferenceLevelButtons));

        return signsAndSymptomsQuestionnaire;
    }


}
