package patient.ui.view;

import org.tourette.common.model.enums.SignalMeasured;
import org.tourette.common.model.SignsAndSymptoms;
import patient.ui.PatientActions;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * Panel that lets the patient choose the signal/s they want to measure during their monitoring session.
 * They can choose among measuring ECG, EMG or both signals. Either way, the measurement takes 10 minutes.
 * The user can also go back to the RegisterSignsAndSymptomsPanel or move forward towards the StartCancelMonitoringPanel
 * if they click the continue button.
 */
public class ChooseSignalToMonitorPanel extends JPanel {
    private final Color PRIMARY_BLUE = new Color(11, 60, 93);   // Deep navy
    private final Color ACCENT_BLUE = new Color(29, 138, 201);  // Bright teal-blue
    private final Color BG_COLOR = new Color(245, 247, 250);    // Soft gray-blue
    private final Color CARD_BLUE = new Color(220, 252, 255);   // Light blue for doctor cards

    private JRadioButton ecgRadioButton;
    private JRadioButton emgRadioButton;
    private JRadioButton bothRadioButton;
    private ButtonGroup signalGroup;

    private JButton backButton;
    private JButton continueButton;

    private final PatientActions patientActions;
    private final SignsAndSymptoms submittedQuestionnaire;

    /**
     * Constructor for the class that calls all the methods that set the GUI up.
     * @param patientActions instance of the interface that defines all the methods implemented in PatientController.
     * @param submittedQuestionnaire object of SignsAndSymptoms that represents the questionnaire answered by the patient.
     */
    public ChooseSignalToMonitorPanel(PatientActions patientActions, SignsAndSymptoms submittedQuestionnaire) {
        this.patientActions = patientActions;
        this.submittedQuestionnaire = submittedQuestionnaire;

        setLayout(new BorderLayout(0, 15));
        setBackground(BG_COLOR);
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Create the main card container that holds everything
        JPanel containerCard = new JPanel(new BorderLayout(0, 20));
        containerCard.setBackground(Color.WHITE);
        containerCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 225, 230)),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));

        // Set the header of the panel
        setHeaderPanel();

        // Method that sets the buttons so the user can select what signal/s they want to measure
        setCenterOptions(containerCard);

        // Method that sets the bottoms that lie on the bottom of the panel: CONTINUE and BACK
        setBottomButtons(containerCard);

        add(containerCard, BorderLayout.CENTER);

        // Set up the action listeners
        setUpListeners();
    }

    /**
     * Method that sets the header of the panel.
     */
    private void setHeaderPanel(){
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(Color.WHITE);
        headerPanel.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(220, 225, 230)),
                BorderFactory.createEmptyBorder(18, 15, 18, 15)));

        JLabel titleLabel = new JLabel("Select Signal to Monitor", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titleLabel.setForeground(PRIMARY_BLUE);
        headerPanel.add(titleLabel, BorderLayout.CENTER);

        add(headerPanel, BorderLayout.NORTH);
    }

    /**
     * Method that sets the buttons in the center of the panel: ECG, EMG or BOTH.
     * @param containerCard receives the created panel.
     */
    private void setCenterOptions(JPanel containerCard) {
        JPanel centerWrapper = new JPanel(new BorderLayout(0, 15));
        centerWrapper.setBackground(Color.WHITE);

        JLabel instructionLabel = new JLabel("Choose which signal(s) you would like to record during your session:");
        instructionLabel.setFont(new Font("Arial", Font.BOLD, 14));
        instructionLabel.setForeground(PRIMARY_BLUE);
        centerWrapper.add(instructionLabel, BorderLayout.NORTH);

        JPanel optionsPanel = new JPanel();
        optionsPanel.setLayout(new BoxLayout(optionsPanel, BoxLayout.Y_AXIS));
        optionsPanel.setBackground(Color.WHITE);

        signalGroup = new ButtonGroup();

        // We create the ECG button with a short explanation of its purpose
        ecgRadioButton = createSignalOption(
                optionsPanel,
                "ECG (Electrocardiogram)",
                "Measures heart electrical activity."
        );
        optionsPanel.add(Box.createVerticalStrut(12));

        // We create the EMG button with a short explanation of its purpose
        emgRadioButton = createSignalOption(
                optionsPanel,
                "EMG (Electromyography)",
                "Measures muscle electrical activity."
        );
        optionsPanel.add(Box.createVerticalStrut(12));

        // We create the BOTH button with a short explanation of their purpose
        bothRadioButton = createSignalOption(
                optionsPanel,
                "BOTH (ECG + EMG)",
                "Simultaneously records both heart and muscle electrical activity."
        );

        // Default selection so the user always has a valid choice ready
        ecgRadioButton.setSelected(true);

        centerWrapper.add(optionsPanel, BorderLayout.CENTER);
        containerCard.add(centerWrapper, BorderLayout.CENTER);
    }

    /**
     * Method that creates the panel for the signals buttons.
     * @param parent receives a button by parameter to which it needs to add the title and description.
     * @param titleText String variable that contains the title of the button.
     * @param descriptionText String variable that contains the short description of the button.
     * @return the set radio button.
     */
    private JRadioButton createSignalOption(JPanel parent, String titleText, String descriptionText) {
        JPanel optionCard = new JPanel(new BorderLayout(10, 4));
        optionCard.setBackground(CARD_BLUE);
        optionCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 230, 240)),
                BorderFactory.createEmptyBorder(12, 15, 12, 15)
        ));
        optionCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));

        JRadioButton radioButton = new JRadioButton(titleText);
        radioButton.setBackground(CARD_BLUE);
        radioButton.setFont(new Font("Arial", Font.BOLD, 13));
        radioButton.setForeground(PRIMARY_BLUE);
        radioButton.setFocusPainted(false);

        JLabel descLabel = new JLabel(descriptionText);
        descLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        descLabel.setForeground(new Color(80, 90, 100));

        signalGroup.add(radioButton);
        optionCard.add(radioButton, BorderLayout.NORTH);
        optionCard.add(descLabel, BorderLayout.CENTER);

        // Clicking the card selects its radio button for smoother user experience
        // (so the user knows when a user has selected an option)
        optionCard.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                radioButton.setSelected(true);
            }
        });

        parent.add(optionCard);
        return radioButton;
    }

    /**
     * Method that sets the lower part of the panel with START and CANCEL buttons.
     * @param card receives the panel as parameter.
     */
    private void setBottomButtons(JPanel card) {
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        buttonPanel.setBackground(Color.WHITE);

        backButton = new JButton("Back");
        backButton.setFont(new Font("Arial", Font.BOLD, 14));
        backButton.setForeground(PRIMARY_BLUE);
        backButton.setBackground(Color.WHITE);
        backButton.setFocusPainted(false);
        backButton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 225, 230)),
                BorderFactory.createEmptyBorder(8, 20, 8, 20)
        ));
        buttonPanel.add(backButton);

        continueButton = new JButton("Continue");
        continueButton.setFont(new Font("Arial", Font.BOLD, 14));
        continueButton.setForeground(Color.WHITE);
        continueButton.setBackground(ACCENT_BLUE);
        continueButton.setFocusPainted(false);
        continueButton.setOpaque(true);
        continueButton.setBorderPainted(false);
        continueButton.setBorder(BorderFactory.createEmptyBorder(9, 20, 9, 20));
        buttonPanel.add(continueButton);

        card.add(buttonPanel, BorderLayout.SOUTH);
    }

    /**
     * Method that returns what type of signal is being measured.
     * @return a object of SignalMeasured that established the type of signal/s to be measured.
     */
    private SignalMeasured getSelectedSignal() {
        if (emgRadioButton.isSelected()) {
            return SignalMeasured.EMG;
        } else if (bothRadioButton.isSelected()) {
            return SignalMeasured.BOTH;
        }
        return SignalMeasured.ECG;
    }

    /**
     * Method that provides functionality to the buttons.
     */
    private void setUpListeners() {
        ActionListener listener = new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                Object source = e.getSource();

                if (source == backButton) {
                    if (patientActions != null) {
                        patientActions.showRegisterSignsAndSymptomsPanel();
                    }
                } else if (source == continueButton) {
                    SignalMeasured selectedSignal = getSelectedSignal();
                    // Redirect the flow to the appropriate panel
                    patientActions.showStartCancelMonitoringPanel(selectedSignal, submittedQuestionnaire);
                }
            }
        };

        backButton.addActionListener(listener);
        continueButton.addActionListener(listener);
    }
}