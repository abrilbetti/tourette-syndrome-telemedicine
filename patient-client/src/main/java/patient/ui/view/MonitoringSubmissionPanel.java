package patient.ui.view;

import patient.model.MonitoringSession;
import patient.ui.PatientActions;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.format.DateTimeFormatter;

/**
 * Panel used to submit a completed monitoring session to the hospital server.
 * Displays the monitoring session information, the submission status and the number of physiological signal blocks confirmed by the server.
 * Allows the patient to submit or retry the submission of the monitoring session, or return to the dashboard while preserving the recording.
 * The submission logic and the management of the recorded information are handled by PatientController.
 */
public class MonitoringSubmissionPanel extends JPanel {
    private final PatientActions patientActions;
    private JLabel statusLabel;
    private JLabel confirmedBlocksLabel;
    private JProgressBar submissionProgressBar;
    private JButton submitButton;
    private JButton backButton;
    private final int totalBlocks;

    // Color scheme matching TicTrack
    private final Color PRIMARY_BLUE = new Color(11, 60, 93);
    private final Color ACCENT_BLUE = new Color(29, 138, 201);
    private final Color BG_COLOR = new Color(245, 247, 250);

    /**
     * Creates the panel used to submit a successfully recorded monitoring session to the hospital server.
     */
    public MonitoringSubmissionPanel(MonitoringSession monitoringSession, int recordedFrames, int samplingFrequency,
                                     int totalBlocks, PatientActions patientActions) {
        // NOTE: we pass the number of recorded frames to the panel, since the GUI only needs to know how many frames have
        //been acquired, it is PatientController who manage them
        this.patientActions = patientActions;
        this.totalBlocks = totalBlocks;
        setLayout(new BorderLayout(15, 15));
        setBackground(BG_COLOR);
        setBorder(new EmptyBorder(15, 15, 15, 15));

        setHeader();
        setSubmissionInformation(monitoringSession, recordedFrames, samplingFrequency);
        setNavigationButtons();
        setUpListeners();
    }

    /**
     * Creates the header of the submission panel.
     */
    private void setHeader() {
        JLabel titleLabel = new JLabel("Monitoring Submission", SwingConstants.CENTER);

        titleLabel.setFont(new Font("Arial", Font.BOLD, 22));
        titleLabel.setForeground(PRIMARY_BLUE);
        titleLabel.setOpaque(true);
        titleLabel.setBackground(Color.WHITE);
        titleLabel.setBorder(new EmptyBorder(20, 20, 20, 20));
        add(titleLabel, BorderLayout.NORTH);
    }

    /**
     * Displays the monitoring session summary and the progress of the server submission.
     */
    private void setSubmissionInformation(MonitoringSession monitoringSession, int recordedFrames, int samplingFrequency) {
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(Color.WHITE);
        contentPanel.setBorder(new EmptyBorder(25, 25, 25, 25));

        // Monitoring session summary
        JPanel summaryPanel = new JPanel(new GridLayout(7, 1, 0, 8));
        summaryPanel.setBackground(new Color(218, 247, 252));
        summaryPanel.setBorder(new EmptyBorder(15, 15, 15, 15));
        JLabel summaryTitle = new JLabel("Monitoring session summary");
        summaryTitle.setFont(new Font("Arial", Font.BOLD, 16));
        summaryTitle.setForeground(PRIMARY_BLUE);
        summaryPanel.add(summaryTitle);

        // Format used to display the monitoring timestamps
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
        summaryPanel.add(new JLabel("Start time: " + monitoringSession.getStartTime().format(formatter)));
        summaryPanel.add(new JLabel("End time: " + monitoringSession.getEndTime().format(formatter)));
        summaryPanel.add(new JLabel("Selected signal(s): " + monitoringSession.getSignalMeasured()));
        summaryPanel.add(new JLabel("Recorded frames: " + recordedFrames));
        summaryPanel.add(new JLabel("Sampling frequency: " + samplingFrequency + " Hz"));
        summaryPanel.add(new JLabel("Target duration: " + recordedFrames / samplingFrequency / 60 + " minutes"));
        summaryPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 230));
        contentPanel.add(summaryPanel);
        contentPanel.add(Box.createVerticalStrut(40));

        // Submission status
        statusLabel = new JLabel("Ready to submit monitoring session");
        statusLabel.setFont(new Font("Arial", Font.BOLD, 18));
        statusLabel.setForeground(ACCENT_BLUE);
        statusLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        contentPanel.add(statusLabel);
        contentPanel.add(Box.createVerticalStrut(25));

        // Confirmed blocks
        confirmedBlocksLabel = new JLabel("Confirmed blocks: 0 / " + totalBlocks);
        confirmedBlocksLabel.setFont(new Font("Arial", Font.BOLD, 16));
        confirmedBlocksLabel.setForeground(PRIMARY_BLUE);
        confirmedBlocksLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        contentPanel.add(confirmedBlocksLabel);
        contentPanel.add(Box.createVerticalStrut(15));

        // Progress bar
        submissionProgressBar = new JProgressBar(0, totalBlocks);
        submissionProgressBar.setValue(0);
        submissionProgressBar.setStringPainted(true);
        submissionProgressBar.setForeground(ACCENT_BLUE);
        submissionProgressBar.setMaximumSize(new Dimension(700, 30));
        submissionProgressBar.setAlignmentX(Component.CENTER_ALIGNMENT);

        contentPanel.add(submissionProgressBar);
        contentPanel.add(Box.createVerticalGlue());
        add(contentPanel, BorderLayout.CENTER);
    }

    /**
     * Creates the buttons used to initiate or resume submission and return to the patient's dashboard.
     */
    private void setNavigationButtons() {
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        buttonPanel.setBackground(Color.WHITE);

        backButton = new JButton("Back to Dashboard");
        backButton.setForeground(PRIMARY_BLUE);

        submitButton = new JButton("Submit Monitoring");
        submitButton.setBackground(ACCENT_BLUE);
        submitButton.setForeground(Color.WHITE);
        submitButton.setOpaque(true);
        submitButton.setBorderPainted(false);

        buttonPanel.add(backButton);
        buttonPanel.add(submitButton);

        add(buttonPanel, BorderLayout.SOUTH);
    }

    /**
     * Associates the navigation buttons with the corresponding controller actions.
     */
    private void setUpListeners() {
        ActionListener listener = new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {

                if (e.getSource() == submitButton) {

                    patientActions.submitMonitoringWorkflow();

                } else if (e.getSource() == backButton) {
                    patientActions.showPatientMainPanel();
                }
            }
        };

        submitButton.addActionListener(listener);
        backButton.addActionListener(listener);
    }

    /**
     * Updates the text describing the current submission stage.
     */
    public void updateSubmissionStatus(String status) {
        statusLabel.setText(status);
        statusLabel.setForeground(ACCENT_BLUE); // blue again, in case the previous attempt failed (orange)
    }

    /**
     * Updates the number of physiological signal blocks successfully confirmed by the hospital server.
     */
    public void updateSubmissionProgress(int confirmedBlocks) {
        if (confirmedBlocks < 0 || confirmedBlocks > totalBlocks) {
            throw new IllegalArgumentException("Invalid number of confirmed blocks");
        }

        submissionProgressBar.setValue(confirmedBlocks);
        confirmedBlocksLabel.setText("Confirmed blocks: " + confirmedBlocks + " / " + totalBlocks);
    }

    /**
     * Enables or disables user interaction according to whether a submission is currently in progress.
     */
    public void setSubmissionInProgress(boolean inProgress) {
        submitButton.setEnabled(!inProgress);
        backButton.setEnabled(!inProgress);

        if (inProgress) {
            submitButton.setText("Submitting...");
        } else {
            submitButton.setText("Submit Monitoring");
        }
    }

    /**
     * Updates the panel after an unsuccessful submission, allowing the patient to retry.
     */
    public void showSubmissionFailure(String message) {
        statusLabel.setText(message);
        statusLabel.setForeground(new Color(180, 83, 9));

        setSubmissionInProgress(false);

        submitButton.setText("Retry Submission");
    }

    /**
     * Updates the panel after the entire monitoring session has been successfully submitted.
     */
    public void showSubmissionSuccess() {
        statusLabel.setText("Monitoring session submitted successfully!");
        statusLabel.setForeground(new Color(21, 128, 61));

        updateSubmissionProgress(totalBlocks);

        submitButton.setEnabled(false);
        submitButton.setText("Submission Complete");

        backButton.setEnabled(true);
    }
}