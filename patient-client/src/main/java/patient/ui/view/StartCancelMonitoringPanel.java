package patient.ui.view;

import org.tourette.common.model.Patient;
import org.tourette.common.model.SignsAndSymptoms;
import org.tourette.common.model.enums.SignalMeasured;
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
    private static final int SAMPLING_FREQUENCY = 100; // Hz (adjust if your BITalino uses another rate)
    private static final int TARGET_DURATION_SECONDS = 10 * 60; // Nominal 10-minute acquisition target
    private static final int DESIRED_FRAMES = SAMPLING_FREQUENCY * TARGET_DURATION_SECONDS; // e.g., 60,000 frames

    private static final int EMG_CHANNEL = 0;
    private static final int ECG_CHANNEL = 1;
    private final Color PRIMARY_BLUE = new Color(11, 60, 93);   // Deep navy
    private final Color ACCENT_BLUE = new Color(29, 138, 201);  // Bright teal-blue
    private final Color BG_COLOR = new Color(245, 247, 250);    // Soft gray-blue
    private final Color CARD_BLUE = new Color(220, 252, 255);   // Light blue info card

    private final Patient loggedInPatient;
    private final SignalMeasured signalMeasured;
    private final SignsAndSymptoms questionnaire;
    private final PatientActions patientActions;
    private final MonitoringService monitoringService;
    private final String bitalinoMacAddress;

    private JLabel statusLabel;
    private JLabel timerLabel;
    private JLabel framesLabel;
    private JButton startButton;
    private JButton cancelButton;

    private Timer uiPollTimer;
    private int elapsedSeconds = 0;
    private int tickCounter = 0;
    private boolean isMonitoringActive = false;
    private int currentStage = 0; // 0 = none, 1 = first signal, 2 = second signal (when BOTH)

    /**
     * Constructor for the class.
     * @param loggedInPatient receives a Patient object that contains the logged in patient.
     * @param signalMeasured SignalMeasured object that established what signal/s are going to be measured.
     * @param questionnaire SignsAndSymptoms object that contain the questionnaire answered by the user.
     * @param patientActions instance of the interface that defines all the methods implemented in PatientController.
     */
    public StartCancelMonitoringPanel(Patient loggedInPatient, SignalMeasured signalMeasured, SignsAndSymptoms questionnaire,
                                      PatientActions patientActions, MonitoringService monitoringService, String bitalinoMacAddress) {
        this.loggedInPatient = loggedInPatient;
        this.signalMeasured = signalMeasured;
        this.questionnaire = questionnaire;
        this.patientActions = patientActions;
        this.monitoringService = monitoringService;
        this.bitalinoMacAddress = bitalinoMacAddress;

        setLayout(new BorderLayout(0, 15));
        setBackground(BG_COLOR);
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel containerCard = new JPanel(new BorderLayout(0, 20));
        containerCard.setBackground(Color.WHITE);
        containerCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 225, 230)),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));

        // Set the header of the panel
        setHeaderPanel();

        // Method that sets the buttons so the user can start or cancel the monitoring of the signal/s
        setCenterContent(containerCard);

        // Method that sets the bottoms that lie on the bottom of the panel: CONTINUE and BACK
        setBottomButtons(containerCard);

        add(containerCard, BorderLayout.CENTER);

        // Method that updates the display of the timer
        updateElapsedDisplay();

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

        int totalCalls = (signalMeasured == SignalMeasured.BOTH) ? 2 : 1;
        JLabel durationNoteLabel = new JLabel(
                "Target: " + DESIRED_FRAMES + " frames (approximately 10 minutes long recording, excluding connect/disconnect. Get comfy!)"
        );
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

        framesLabel = new JLabel("Target frames: " + DESIRED_FRAMES + " per signal", SwingConstants.CENTER);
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

    /**
     * Method that starts the monitoring session.
     */
    private void startMonitoringSession() {
        // First we check that there is not an active monitoring session and that the monitoring service is not null
        if (isMonitoringActive || monitoringService == null) {
            return;
        }

        try {
            isMonitoringActive = true;
            elapsedSeconds = 0;
            tickCounter = 0;
            currentStage = 1;
            updateElapsedDisplay();
            startButton.setEnabled(false);

            if (signalMeasured == SignalMeasured.EMG) {
                statusLabel.setText("Acquiring EMG (" + DESIRED_FRAMES + " frames)...");
                framesLabel.setText("Recording EMG channel [" + EMG_CHANNEL + "]");
                monitoringService.startMonitoring(bitalinoMacAddress, SAMPLING_FREQUENCY, new int[]{EMG_CHANNEL}, DESIRED_FRAMES);
            } else {
                // ECG first (also used as stage 1 when signalMeasured == SignalMeasured.BOTH)
                String stageSuffix = (signalMeasured == SignalMeasured.BOTH) ? " [1/2]" : "";
                statusLabel.setText("Acquiring ECG" + stageSuffix + " (" + DESIRED_FRAMES + " frames)...");
                framesLabel.setText("Recording ECG channel [" + ECG_CHANNEL + "]");
                monitoringService.startMonitoring(bitalinoMacAddress, SAMPLING_FREQUENCY, new int[]{ECG_CHANNEL}, DESIRED_FRAMES);
            }

            uiPollTimer = new Timer(250, new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    pollAcquisitionProgress();
                }
            });
            uiPollTimer.start();
        } catch (IllegalArgumentException | IllegalStateException ex) {
            stopTimer();
            isMonitoringActive = false;
            currentStage = 0;
            startButton.setEnabled(true);
            statusLabel.setText("Could not start monitoring");
            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Monitoring Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    /**
     * Callback method that is triggered every 250ms by uiPollTimer while the signal acquisition is running.
     * This method enables the UI thread to safely check status and update the screen without freezing.
     */
    private void pollAcquisitionProgress() {
        tickCounter++;
        if (tickCounter % 4 == 0) {
            elapsedSeconds++;
            updateElapsedDisplay();
        }

        boolean currentStageDone = !monitoringService.isAcquisitionThreadAlive();

        if (!currentStageDone) {
            return;
        }

        if (signalMeasured == SignalMeasured.BOTH && currentStage == 1) {
            // First signal (ECG) finished -> start second signal (EMG)
            currentStage = 2;
            statusLabel.setText("Acquiring EMG [2/2] (" + DESIRED_FRAMES + " frames)...");
            framesLabel.setText("Recording EMG channel [" + EMG_CHANNEL + "]");
            try {
                monitoringService.startMonitoring(bitalinoMacAddress, SAMPLING_FREQUENCY, new int[]{EMG_CHANNEL}, DESIRED_FRAMES);
            } catch (IllegalArgumentException | IllegalStateException ex) {
                stopTimer();
                isMonitoringActive = false;
                currentStage = 0;
                startButton.setEnabled(true);
                JOptionPane.showMessageDialog(
                        this,
                        "Error starting second signal: " + ex.getMessage(),
                        "Monitoring Error",
                        JOptionPane.ERROR_MESSAGE
                );
            }
            return;
        }

        // All desired frames for the selected signal(s) have been acquired
        stopTimer();
        isMonitoringActive = false;
        currentStage = 0;
        startButton.setEnabled(true);
        statusLabel.setText("Acquisition complete (" + DESIRED_FRAMES + " frames).");
        framesLabel.setText("Finished in " + formatMinutesSeconds(elapsedSeconds) + " active time");

        JOptionPane.showMessageDialog(
                this,
                "Monitoring frame acquisition completed.",
                "Monitoring Completed",
                JOptionPane.INFORMATION_MESSAGE
        );

        // TODO: Send/store completed session data (using loggedInPatient, questionnaire, signalMeasured)
        if (patientActions != null) {
            patientActions.showMainPanelPatient();
        }    }

    /**
     * Method that cancels the monitoring session. This method stops the measurement but does not send anything to the server.
     * That is, if the monitoring session is cancelled, the data is not stored.
     */
    private void cancelMonitoringSession() {
        stopTimer();
        isMonitoringActive = false;
        currentStage = 0;
        elapsedSeconds = 0;
        tickCounter = 0;
        updateElapsedDisplay();
        startButton.setEnabled(true);
        statusLabel.setText("Monitoring cancelled (no data sent to server).");

        if (monitoringService != null) {
            monitoringService.stopMonitoring();
        }
        // TODO: set MonitoringState as CANCELLED and send server request
        //patientActions.handleCancelledMonitoring(); --> idk if this is PatientController's responsibility or not

        if (patientActions != null) {
            patientActions.showMainPanelPatient();
        }
    }

    /**
     * Method that stops the timer.
     */
    private void stopTimer() {
        if (uiPollTimer != null) {
            uiPollTimer.stop();
            uiPollTimer = null;
        }
    }

    /**
     * Method that updates the timer display.
     */
    private void updateElapsedDisplay() {
        timerLabel.setText(formatMinutesSeconds(elapsedSeconds));
    }

    private String formatMinutesSeconds(int totalSeconds) {
        int minutes = totalSeconds / 60;
        int seconds = totalSeconds % 60;
        return String.format("%02d:%02d", minutes, seconds);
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
                    startMonitoringSession();
                } else if (source == cancelButton) {
                    cancelMonitoringSession();
                }
            }
        };

        startButton.addActionListener(listener);
        cancelButton.addActionListener(listener);
    }
}