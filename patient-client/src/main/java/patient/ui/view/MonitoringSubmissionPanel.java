package patient.ui.view;

import patient.model.MonitoringSession;
import patient.ui.PatientActions;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.format.DateTimeFormatter;

/**
 * Panel that sends a finished recording to the hospital server.
 * The questionnaire was already sent before the recording. This panel shows what is going to be sent (signal, date and
 * time, number of frames), a progress bar with the blocks confirmed by the server, and three buttons:
 *
 *     Send to hospital": sends the session and the 60 blocks (if it fails, the same button tries again)
 *     "Back to dashboard": keeps the recording in memory, so it can be sent later
 *     "Discard recording": deletes the recording without sending it (after a confirmation)
 *
 * Like the other panels, it does not decide anything
 */
public class MonitoringSubmissionPanel extends JPanel {

    // GUI color scheme (the same as the other patient panels)
    private final Color PRIMARY_BLUE = new Color(11, 60, 93);   // Deep navy
    private final Color ACCENT_BLUE = new Color(29, 138, 201);  // Bright teal-blue
    private final Color BG_COLOR = new Color(245, 247, 250);    // Soft gray-blue
    private final Color CARD_BLUE = new Color(220, 252, 255);   // Light blue info card
    private final Color ERROR_RED = new Color(176, 0, 32);      // Dark red for errors

    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    // Communication with PatientController
    private final PatientActions patientActions;
    private final int totalBlocks;

    // GUI components that the controller updates
    private JProgressBar progressBar;
    private JLabel statusLabel;
    private JButton sendButton;
    private JButton backButton;
    private JButton discardButton;

    /**
     * Constructor of the panel.
     * @param patientActions instance of the interface that defines all the methods implemented in PatientController
     * @param monitoringSession finished monitoring session (state PENDING_SUBMISSION) that is going to be sent
     * @param recordedFrames number of frames recorded per signal (60,000 for 10 minutes at 100 Hz)
     * @param totalBlocks number of blocks of the submission (60 blocks of 1000 frames)
     */
    public MonitoringSubmissionPanel(PatientActions patientActions, MonitoringSession monitoringSession, int recordedFrames,
                                     int totalBlocks) {
        this.patientActions = patientActions;
        this.totalBlocks = totalBlocks;

        setLayout(new BorderLayout(0, 15));
        setBackground(BG_COLOR);
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel containerCard = new JPanel(new BorderLayout(0, 20));
        containerCard.setBackground(Color.WHITE);
        containerCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 225, 230)),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)));

        setHeaderPanel();
        setCenterContent(containerCard, monitoringSession, recordedFrames);
        setBottomButtons(containerCard);
        add(containerCard, BorderLayout.CENTER);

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
                BorderFactory.createEmptyBorder(18, 15, 18, 15)));

        JLabel titleLabel = new JLabel("Send Your Recording to the Hospital", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titleLabel.setForeground(PRIMARY_BLUE);
        headerPanel.add(titleLabel, BorderLayout.CENTER);

        add(headerPanel, BorderLayout.NORTH);
    }

    /**
     * Method that sets the summary of the recording, the progress bar and the status text.
     * @param containerCard panel where the content is added
     * @param monitoringSession finished monitoring session
     * @param recordedFrames number of frames recorded per signal
     */
    private void setCenterContent(JPanel containerCard, MonitoringSession monitoringSession, int recordedFrames) {
        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.setBackground(Color.WHITE);

        // Summary of what is going to be sent
        JPanel summaryCard = new JPanel(new GridLayout(4, 1, 0, 6));
        summaryCard.setBackground(CARD_BLUE);
        summaryCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 230, 240)),
                BorderFactory.createEmptyBorder(14, 16, 14, 16)));
        summaryCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 130));

        summaryCard.add(summaryLabel("Signal(s): " + monitoringSession.getSignalMeasured(), true));
        String start = monitoringSession.getStartTime() != null ? monitoringSession.getStartTime().format(DATE_TIME) : "-";
        String end = monitoringSession.getEndTime() != null ? monitoringSession.getEndTime().format(DATE_TIME) : "-";
        summaryCard.add(summaryLabel("Recorded from " + start + " to " + end, false));
        summaryCard.add(summaryLabel(recordedFrames + " frames per signal (100 Hz), sent in " + totalBlocks + " parts", false));
        summaryCard.add(summaryLabel("Your signs and symptoms questionnaire has already been received by the hospital", false));
        centerPanel.add(summaryCard);
        centerPanel.add(Box.createVerticalStrut(24));

        // Progress of the submission: one step per block confirmed by the server
        progressBar = new JProgressBar(0, totalBlocks);
        progressBar.setStringPainted(true);
        progressBar.setString("0 / " + totalBlocks + " parts sent");
        progressBar.setFont(new Font("Arial", Font.BOLD, 13));
        progressBar.setForeground(ACCENT_BLUE);
        progressBar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
        centerPanel.add(progressBar);
        centerPanel.add(Box.createVerticalStrut(14));

        statusLabel = new JLabel("Press \"Send to hospital\" to send your recording", SwingConstants.CENTER);
        statusLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        statusLabel.setFont(new Font("Arial", Font.BOLD, 14));
        statusLabel.setForeground(ACCENT_BLUE);
        centerPanel.add(statusLabel);

        containerCard.add(centerPanel, BorderLayout.CENTER);
    }

    private JLabel summaryLabel(String text, boolean bold) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Arial", bold ? Font.BOLD : Font.PLAIN, bold ? 14 : 12));
        label.setForeground(bold ? PRIMARY_BLUE : new Color(80, 90, 100));
        return label;
    }

    /**
     * Method that sets the three buttons at the bottom of the panel.
     * @param card panel where the buttons are added
     */
    private void setBottomButtons(JPanel card) {
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        buttonPanel.setBackground(Color.WHITE);

        backButton = secondaryButton("Back to dashboard");
        buttonPanel.add(backButton);

        discardButton = secondaryButton("Discard recording");
        buttonPanel.add(discardButton);

        sendButton = new JButton("Send to hospital");
        sendButton.setFont(new Font("Arial", Font.BOLD, 14));
        sendButton.setForeground(Color.WHITE);
        sendButton.setBackground(ACCENT_BLUE);
        sendButton.setFocusPainted(false);
        sendButton.setOpaque(true);
        sendButton.setBorderPainted(false);
        sendButton.setBorder(BorderFactory.createEmptyBorder(9, 22, 9, 22));
        buttonPanel.add(sendButton);

        card.add(buttonPanel, BorderLayout.SOUTH);
    }

    private JButton secondaryButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setForeground(PRIMARY_BLUE);
        button.setBackground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 225, 230)),
                BorderFactory.createEmptyBorder(8, 22, 8, 22)));
        return button;
    }

    // PUBLIC METHODS SO THAT PatientController CAN UPDATE THE PANEL DURING THE SUBMISSION

    /**
     * Shows how many blocks the server has confirmed.
     * @param confirmedBlocks number of blocks confirmed with OK
     */
    public void showProgress(int confirmedBlocks) {
        progressBar.setValue(confirmedBlocks);
        progressBar.setString(confirmedBlocks + " / " + totalBlocks + " parts sent");
    }

    /**
     * Shows a short text about the submission.
     * @param text text for the patient
     * @param isError true to show it in red (something failed)
     */
    public void showStatus(String text, boolean isError) {
        statusLabel.setText(text);
        statusLabel.setForeground(isError ? ERROR_RED : ACCENT_BLUE);
    }

    /**
     * While the recording is being sent, the buttons are disabled (the patient cannot send twice, discard the
     * recording or leave in the middle). When the submission fails, the buttons are enabled again and the send
     * button becomes "Try again".
     * @param sending true when the submission starts, false when it fails
     */
    public void setSending(boolean sending) {
        sendButton.setEnabled(!sending);
        backButton.setEnabled(!sending);
        discardButton.setEnabled(!sending);
        if (!sending) {
            sendButton.setText("Try again");
        }
    }

    /**
     * Method that provides functionality to the buttons.
     */
    private void setUpListeners() {
        ActionListener listener = new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                Object source = e.getSource();
                if (source == sendButton) {
                    patientActions.submitMonitoring();
                } else if (source == backButton) {
                    patientActions.showPatientMainPanel(); // the recording is kept in the controller
                } else if (source == discardButton) {
                    patientActions.discardPendingRecording();
                }
            }
        };
        sendButton.addActionListener(listener);
        backButton.addActionListener(listener);
        discardButton.addActionListener(listener);
    }
}