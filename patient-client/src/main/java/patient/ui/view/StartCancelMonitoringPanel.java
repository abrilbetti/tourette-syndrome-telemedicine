package patient.ui.view;

import patient.model.Patient;
import patient.model.SignsAndSymptoms;
import patient.model.enums.SignalMeasured;
import patient.service.MonitoringService;
import patient.ui.PatientActions;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;


/**
 * Panel that lets the patient start or cancel a frame-based monitoring session (of fixed-duration of 10 minutes, excluding
 * connection and disconnection time) for the previously selected signal/s (ECG, EMG, or BOTH).
 */
public class StartCancelMonitoringPanel extends JPanel {
    // GUI color scheme
    private final Color PRIMARY_BLUE = new Color(11, 60, 93);   // Deep navy
    private final Color ACCENT_BLUE = new Color(29, 138, 201);  // Bright teal-blue
    private final Color BG_COLOR = new Color(245, 247, 250);    // Soft gray-blue
    private final Color CARD_BLUE = new Color(220, 252, 255);   // Light blue info card

    // Information displayed by the panel. NOTE: the panel needs these values to display information to the patient, but it does
    //not need to decide what their values should be, that is the PatientController responsibility
    private final SignalMeasured signalMeasured;
    private final int desiredFrames;

    // Communication with PatientController
    private final PatientActions patientActions;

    // GUI components
    private JLabel statusLabel;
    private JLabel timerLabel;
    private JLabel framesLabel;
    private JButton startButton;
    private JButton cancelButton;

    /**
     * Constructor for the class.
     * @param patientActions instance of the interface that defines all the methods implemented in PatientController.
     * @param signalMeasured SignalMeasured object that established what signal/s are going to be measured.
     */
    public StartCancelMonitoringPanel(PatientActions patientActions, SignalMeasured signalMeasured, int desiredFrames) {
        this.patientActions = patientActions;
        this.signalMeasured = signalMeasured;
        this.desiredFrames = desiredFrames;

        setLayout(new BorderLayout(0, 15));
        setBackground(BG_COLOR);
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel containerCard = new JPanel(new BorderLayout(0, 20));
        containerCard.setBackground(Color.WHITE);
        containerCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 225, 230)),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)));

        // Set the header of the panel
        setHeaderPanel();

        // Method that sets the buttons so the user can start or cancel the monitoring of the signal/s
        setCenterContent(containerCard);

        // Method that sets the bottoms that lie on the bottom of the panel: CONTINUE and BACK
        setBottomButtons(containerCard);

        add(containerCard, BorderLayout.CENTER);

        // Set up the action listeners
        setUpListeners();
    }

    /**
     * Method that sets the header of the panel.
     */
    private void setHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(Color.WHITE);
        headerPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 225, 230)),
                BorderFactory.createEmptyBorder(18, 15, 18, 15)
        ));

        JLabel titleLabel = new JLabel("Monitoring Session", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titleLabel.setForeground(PRIMARY_BLUE);
        headerPanel.add(titleLabel, BorderLayout.CENTER);

        add(headerPanel, BorderLayout.NORTH);
    }

    /**
     * Method that sets the summary, status, elapsed time, and frame info in the center of the panel.
     *
     * @param containerCard receives the created panel.
     */
    private void setCenterContent(JPanel containerCard) {
        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.setBackground(Color.WHITE);

        JPanel summaryCard = new JPanel(new GridLayout(2, 1, 0, 6));
        summaryCard.setBackground(CARD_BLUE);
        summaryCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 230, 240)),
                BorderFactory.createEmptyBorder(14, 16, 14, 16)
        ));
        summaryCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));

        String signalText = (signalMeasured != null) ? signalMeasured.name() : "NOT SPECIFIED";
        JLabel signalLabel = new JLabel("Selected Signal(s): " + signalText);
        signalLabel.setFont(new Font("Arial", Font.BOLD, 14));
        signalLabel.setForeground(PRIMARY_BLUE);

        JLabel durationNoteLabel = new JLabel("Target: " + desiredFrames +
                " frames (approximately 10 minutes long recording, excluding connect/disconnect. Get comfy!)");
        durationNoteLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        durationNoteLabel.setForeground(new Color(80, 90, 100));

        summaryCard.add(signalLabel);
        summaryCard.add(durationNoteLabel);

        centerPanel.add(summaryCard);
        centerPanel.add(Box.createVerticalStrut(24));

        // Status label
        statusLabel = new JLabel("Ready to start monitoring", SwingConstants.CENTER);
        statusLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        statusLabel.setFont(new Font("Arial", Font.BOLD, 14));
        statusLabel.setForeground(ACCENT_BLUE);

        centerPanel.add(statusLabel);
        centerPanel.add(Box.createVerticalStrut(10));

        // Timer label
        timerLabel = new JLabel("00:00", SwingConstants.CENTER);
        timerLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        timerLabel.setFont(new Font("Monospaced", Font.BOLD, 36));
        timerLabel.setForeground(PRIMARY_BLUE);

        centerPanel.add(timerLabel);
        centerPanel.add(Box.createVerticalStrut(8));

        framesLabel = new JLabel("Target frames: " + desiredFrames + " per signal", SwingConstants.CENTER);
        framesLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        framesLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        framesLabel.setForeground(new Color(80, 90, 100));

        centerPanel.add(framesLabel);

        containerCard.add(centerPanel, BorderLayout.CENTER);
    }

    /**
     * Method that sets the lower part of the panel with START and CANCEL buttons.
     *
     * @param card receives the panel as parameter.
     */
    private void setBottomButtons(JPanel card) {
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        buttonPanel.setBackground(Color.WHITE);

        // Cancel button
        cancelButton = new JButton("Cancel");
        cancelButton.setFont(new Font("Arial", Font.BOLD, 14));
        cancelButton.setForeground(PRIMARY_BLUE);
        cancelButton.setBackground(Color.WHITE);
        cancelButton.setFocusPainted(false);
        cancelButton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 225, 230)),
                BorderFactory.createEmptyBorder(8, 22, 8, 22)
        ));
        buttonPanel.add(cancelButton);

        // Start monitoring button
        startButton = new JButton("Start Monitoring");
        startButton.setFont(new Font("Arial", Font.BOLD, 14));
        startButton.setForeground(Color.WHITE);
        startButton.setBackground(ACCENT_BLUE);
        startButton.setFocusPainted(false);
        startButton.setOpaque(true);
        startButton.setBorderPainted(false);
        startButton.setBorder(BorderFactory.createEmptyBorder(9, 22, 9, 22));
        buttonPanel.add(startButton);

        card.add(buttonPanel, BorderLayout.SOUTH);
    }

    // PUBLIC METHODS SO THAT PatientController CAN UPDATE ITS COMPONENTS DURING ACQUISITION
    /**
     * Method that formats a value for display
     * @param totalSeconds
     * @return
     */
    private String formatMinutesSeconds(int totalSeconds) {
        int minutes = totalSeconds / 60;
        int seconds = totalSeconds % 60;
        return String.format("%02d:%02d", minutes, seconds);
    }


    /**
     * Updates the displayed monitoring status.
     * @param status
     */
    public void updateMonitoringStatus(String status) {
        statusLabel.setText(status);
    }

    /**
     * Updates the displayed elapsed time.
     * @param elapsedSeconds
     */
    public void updateElapsedDisplay(int elapsedSeconds) {
        timerLabel.setText(formatMinutesSeconds(elapsedSeconds));
    }

    /**
     * Updates the information displayed about the recorded frames.
     * @param information
     */
    public void updateFramesInformation(String information) {
        framesLabel.setText(information);
    }

    /**
     * Enables or disables the Start Monitoring button.
     * @param enabled
     */
    public void setStartButtonEnabled(boolean enabled) {
        startButton.setEnabled(enabled);
    }

    /**
     * Enables or disables the Cancel button.
     * @param enabled
     */
    public void setCancelButtonEnabled(boolean enabled) {
        cancelButton.setEnabled(enabled);
    }

    /**
     * Method that provides functionality to the buttons.
     */
    private void setUpListeners() {
        ActionListener listener = new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                Object source = e.getSource();

                if (source == startButton) {
                    patientActions.startMonitoring();
                } else if (source == cancelButton) {
                    patientActions.cancelMonitoring();
                }
            }
        };

        startButton.addActionListener(listener);
        cancelButton.addActionListener(listener);
    }
}