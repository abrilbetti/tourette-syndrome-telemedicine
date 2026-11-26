package patient.ui.view;

import patient.model.MonitoringSession;
import patient.model.SignsAndSymptoms;
import patient.ui.PatientActions;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;

import javax.swing.*;
import java.awt.*;

/**
 * Class that creates the GUI for the Medical Reports functionality of the Patient. This class is triggered when the patient
 * clicks on the "Medical Reports" button of the MainPanelPatient
 */
public class MedicalReportsPanel extends JPanel {
    private final Color PRIMARY_BLUE = new Color(11, 60, 93);   // Deep navy
    private final Color ACCENT_BLUE = new Color(29, 138, 201);  // Bright teal-blue
    private final Color BG_COLOR = new Color(245, 247, 250);    // Soft gray-blue
    private final Color CARD_BLUE = new Color(220, 252, 255);   // Light blue for doctor details


    private JButton backButton;
    private JButton exportPDFButton;
    private JButton selectAllButton;
    private JButton clearSelectionButton;

    private PatientActions patientActions;
    private List<MonitoringSession> monitoringSessions;

    private List<JCheckBox> sessionCheckBoxes; // this variable will keep track of the selected monitoring sessions

    public MedicalReportsPanel(List<MonitoringSession> monitoringSessions, PatientActions patientActions) {
        this.monitoringSessions = monitoringSessions;
        this.patientActions = patientActions;
        this.sessionCheckBoxes = new ArrayList<>();

        setLayout(new BorderLayout(0, 15));
        setBackground(BG_COLOR);
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Create the main card container that holds everything
        JPanel containerCard = new JPanel(new BorderLayout(0, 15));
        containerCard.setBackground(Color.WHITE);
        containerCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 225, 230)),
                BorderFactory.createEmptyBorder(18, 15, 18, 15)
        ));

        // Set the header
        setHeaderPanel();

        // Set the content panel
        setTopPanel(containerCard);

        // Set the bottom buttons
        setBottomButtons(containerCard);

        add(containerCard, BorderLayout.CENTER);

        // Set up the listeners for general buttons
        setUpListeners();
    }

    private void setHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(Color.WHITE);
        headerPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 225, 230)),
                BorderFactory.createEmptyBorder(18, 15, 18, 15)
        ));

        JLabel titleLabel = new JLabel("My Medical Reports", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titleLabel.setForeground(PRIMARY_BLUE);
        headerPanel.add(titleLabel, BorderLayout.CENTER);

        add(headerPanel, BorderLayout.NORTH);
    }

    private void setTopPanel(JPanel containerCard) {
        JPanel topContentWrapper = new JPanel(new BorderLayout());
        topContentWrapper.setBackground(Color.WHITE);

        JLabel instructionLabel = new JLabel("Select monitoring sessions below to export as PDF:");
        instructionLabel.setFont(new Font("Arial", Font.BOLD, 14));
        instructionLabel.setForeground(PRIMARY_BLUE);
        topContentWrapper.add(instructionLabel, BorderLayout.WEST);

        // Buttons "select all" and "clear all"
        JPanel toggleButtonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        toggleButtonPanel.setBackground(Color.WHITE);

        selectAllButton = new JButton("Select all");
        selectAllButton.setFont(new Font("Arial", Font.PLAIN, 11));
        selectAllButton.setForeground(PRIMARY_BLUE);
        selectAllButton.setBackground(Color.WHITE);
        selectAllButton.setFocusPainted(false);
        selectAllButton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 205, 210)),
                BorderFactory.createEmptyBorder(4, 10, 4, 10)
        ));
        toggleButtonPanel.add(selectAllButton);

        clearSelectionButton = new JButton("Clear selection");
        clearSelectionButton.setFont(new Font("Arial", Font.PLAIN, 11));
        clearSelectionButton.setForeground(PRIMARY_BLUE);
        clearSelectionButton.setBackground(Color.WHITE);
        clearSelectionButton.setFocusPainted(false);
        clearSelectionButton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 205, 210)),
                BorderFactory.createEmptyBorder(4, 10, 4, 10)
        ));
        toggleButtonPanel.add(clearSelectionButton);

        topContentWrapper.add(toggleButtonPanel, BorderLayout.EAST);
        containerCard.add(topContentWrapper, BorderLayout.NORTH);

        // Scrollable list container using BoxLayout for the monitoring session rows
        JPanel reportsListContentPanel = new JPanel();
        reportsListContentPanel.setLayout(new BoxLayout(reportsListContentPanel, BoxLayout.Y_AXIS));
        reportsListContentPanel.setBackground(Color.WHITE);

        // We populate the table
        if(monitoringSessions != null && !monitoringSessions.isEmpty()) {
            for(MonitoringSession monitoringSession : monitoringSessions) {
                JPanel sessionPanel = new JPanel(new BorderLayout());
                sessionPanel.setBackground(CARD_BLUE);
                sessionPanel.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(200, 230, 240)),
                        BorderFactory.createEmptyBorder(10, 15, 10, 15)
                ));
                sessionPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));

                JPanel sessionDetailsPanel = new JPanel(new GridLayout(2, 2, 10, 2));
                sessionDetailsPanel.setBackground(CARD_BLUE);

                JLabel idLabel = new JLabel("Session ID: " + monitoringSession.getMonitoringSessionID());
                idLabel.setFont(new Font("Arial", Font.BOLD, 12));
                idLabel.setForeground(PRIMARY_BLUE);

                JLabel dateLabel = new JLabel("Date: " + monitoringSession.getStartTime().toLocalDate());
                dateLabel.setFont(new Font("Arial", Font.BOLD, 12));
                dateLabel.setForeground(new Color(80, 90, 100));

                JLabel timeLabel = new JLabel("Time: " + monitoringSession.getStartTime().getHour()+ ": "+ monitoringSession.getStartTime().getMinute() + " - " + monitoringSession.getEndTime().getHour()+ ": "+ monitoringSession.getEndTime().getMinute());
                timeLabel.setFont(new Font("Arial", Font.PLAIN, 12));
                timeLabel.setForeground(new Color(80, 90, 100));

                JLabel signalsLabel = new JLabel("Signals: " + monitoringSession.getSignalMeasured() + " | State: " + monitoringSession.getMonitoringState());
                signalsLabel.setFont(new Font("Arial", Font.PLAIN, 12));
                signalsLabel.setForeground(new Color(80, 90, 100));

                sessionDetailsPanel.add(idLabel);
                sessionDetailsPanel.add(dateLabel);
                sessionDetailsPanel.add(timeLabel);
                sessionDetailsPanel.add(signalsLabel);

                sessionPanel.add(sessionDetailsPanel, BorderLayout.CENTER);

                // Selection Checkbox on the right
                JCheckBox selectCheckbox = new JCheckBox("Select");
                selectCheckbox.setBackground(CARD_BLUE);
                selectCheckbox.setFont(new Font("Arial", Font.BOLD, 12));
                selectCheckbox.setForeground(PRIMARY_BLUE);

                sessionCheckBoxes.add(selectCheckbox);
                sessionPanel.add(selectCheckbox, BorderLayout.EAST);

                reportsListContentPanel.add(sessionPanel);
                reportsListContentPanel.add(Box.createVerticalStrut(10)); // Gap between cards
            }
        } else {
            // If the list of MonitoringSessions was empty, then we say the following
            JLabel emptyLabel = new JLabel("No monitoring sessions found.");
            emptyLabel.setFont(new Font("Arial", Font.ITALIC, 13));
            emptyLabel.setForeground(Color.GRAY);
            reportsListContentPanel.add(emptyLabel);
        }

        JScrollPane scrollPane = new JScrollPane(reportsListContentPanel);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        containerCard.add(scrollPane, BorderLayout.CENTER);
    }

    private void setBottomButtons(JPanel card) {
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        buttonPanel.setBackground(Color.WHITE);

        // Back button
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

        // Export as PDF button
        exportPDFButton = new JButton("Export as PDF");
        exportPDFButton.setFont(new Font("Arial", Font.BOLD, 14));
        exportPDFButton.setForeground(Color.WHITE);
        exportPDFButton.setBackground(ACCENT_BLUE);
        exportPDFButton.setFocusPainted(false);
        exportPDFButton.setOpaque(true);
        exportPDFButton.setBorderPainted(false);
        exportPDFButton.setBorder(BorderFactory.createEmptyBorder(9, 20, 9, 20));
        buttonPanel.add(exportPDFButton);

        card.add(buttonPanel, BorderLayout.SOUTH);
    }

    private void setUpListeners() {
        ActionListener listener = new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                Object source = e.getSource();

                if (source == backButton) {
                    patientActions.showMainPanelPatient();
                } else if (source == selectAllButton) {
                    for (JCheckBox cb : sessionCheckBoxes) {
                        // We check all the sessions
                        cb.setSelected(true);
                    }
                } else if (source == clearSelectionButton) {
                    for (JCheckBox cb : sessionCheckBoxes) {
                        // We clear the selection (set every checkbox to false, unselected)
                        cb.setSelected(false);
                    }
                } else if (source == exportPDFButton) {
                    List<MonitoringSession> selectedSessions = new ArrayList<>();
                    for (int i = 0; i < sessionCheckBoxes.size(); i++) {
                        // If the session is selected, we add it to the list of the selected sessions
                        if (sessionCheckBoxes.get(i).isSelected()) {
                            selectedSessions.add(monitoringSessions.get(i));
                        }
                    }

                    if (selectedSessions.isEmpty()) {
                        // If the user is trying to export as PDF 0 sessions, we throw a warning message
                        JOptionPane.showMessageDialog(
                                MedicalReportsPanel.this,
                                "Please select at least one session to export.",
                                "No Selection",
                                JOptionPane.WARNING_MESSAGE
                        );
                    } else {
                        // TODO delete this lines
                        // TODO: Pass selectedSessions to controller / PDF generator service
                        List<SignsAndSymptoms> questionnaires = new ArrayList<>();

                        SignsAndSymptoms questionnaire1 = new SignsAndSymptoms(1, true, false, 4, true, false, 2, 3, 4);
                        SignsAndSymptoms questionnaire2 = new SignsAndSymptoms(2, true, true, 1, true, true, 4, 2, 2);
                        SignsAndSymptoms questionnaire3 = new SignsAndSymptoms(3, true, false, 3, true, false, 3, 3, 3);
                        SignsAndSymptoms questionnaire4 = new SignsAndSymptoms(4, true, true, 3, true, true, 3, 3, 3);
                        questionnaires.add(questionnaire1);
                        questionnaires.add(questionnaire2);
                        questionnaires.add(questionnaire3);
                        questionnaires.add(questionnaire4);

                        // TODO implement the protocol so that the signs and symptoms are obtained
//                        for(MonitoringSession session : selectedSessions) {
//                            questionnaires.add(session.getSignsAndSymptomsID())
//                        }
                        patientActions.exportSessionsAsPDF(selectedSessions, questionnaires);
                        JOptionPane.showMessageDialog(
                                MedicalReportsPanel.this,
                                "Exporting " + selectedSessions.size() + " report(s) as PDF...",
                                "Export Successful",
                                JOptionPane.INFORMATION_MESSAGE
                        );
                        // We redirect the user to the MainPanel again
                        patientActions.showMainPanelPatient();
                    }
                }
            }
        };

        backButton.addActionListener(listener);
        selectAllButton.addActionListener(listener);
        clearSelectionButton.addActionListener(listener);
        exportPDFButton.addActionListener(listener);
    }
}
