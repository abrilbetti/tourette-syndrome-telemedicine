package org.tourette.doctor.ui.view;

import org.tourette.doctor.infrastructure.protocol.DoctorProtocol;
import org.tourette.doctor.model.Doctor;
import org.tourette.doctor.model.MonitoringSession;
import org.tourette.doctor.model.Patient;
import org.tourette.doctor.model.SignsAndSymptoms;
import org.tourette.doctor.model.enums.MonitoringState;
import org.tourette.doctor.model.enums.SignalMeasured;
import org.tourette.doctor.ui.DoctorActions;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

import static org.tourette.doctor.ui.view.TicTrackStyle.*;

/**
 * Dashboard of the doctor (the screen after the login).
 * <ul>
 *     <li>Left: the account of the doctor and the list of his/her patients. Each patient shows how many sessions
 *     have signals and still have no comment ("to review").</li>
 *     <li>Center, for the selected patient: the "Monitoring sessions" tab (table of sessions; for the selected
 *     session: the questionnaire filled in before it, buttons to see the ECG and EMG, and the comment of the doctor)
 *     and the "Signs and symptoms" tab (all the questionnaires with their date).</li>
 * </ul>
 * The panel never talks to the server: it calls DoctorActions, and the controller gives it the data with
 * showPatients() and showPatientRecords().
 */
public class MainPanelDoctor extends JPanel {

    private static final String EMPTY = "EMPTY";
    private static final String DETAILS = "DETAILS";

    private final DoctorActions doctorActions;

    // Left: patients
    private final DefaultListModel<Patient> patientListModel = new DefaultListModel<>();
    private final JList<Patient> patientList = new JList<>(patientListModel);
    private final JLabel patientsTitleLabel = title("My patients", 16);
    private final JButton refreshButton = primaryButton("Refresh");
    private boolean updatingList = false; // true while the program (not the doctor) changes the selected patient

    // Center: empty message or details of the selected patient
    private final CardLayout centerLayout = new CardLayout();
    private final JPanel centerPanel = new JPanel(centerLayout);
    private final JLabel emptyLabel = new JLabel("", SwingConstants.CENTER);
    private final JLabel patientNameLabel = title("", 20);
    private final JLabel patientInfoLabel = new JLabel();
    private final JTabbedPane tabs = new JTabbedPane();

    // Sessions tab
    private final DefaultTableModel sessionsModel = readOnlyTableModel("Session", "Date", "Duration", "Signals", "State", "Comment");
    private final JTable sessionsTable = new JTable(sessionsModel);
    private final JLabel sessionTitleLabel = title("", 14);
    private final JLabel questionnaireLabel = new JLabel();
    private final JButton showEcgButton = coloredButton("Show ECG", RED);
    private final JButton showEmgButton = primaryButton("Show EMG");
    private final JTextArea commentArea = new JTextArea(5, 30);
    private final JLabel commentInfoLabel = new JLabel(" ");
    private final JLabel counterLabel = new JLabel(" ");
    private final JButton saveCommentButton = coloredButton("Save comment", GREEN);

    // Signs and symptoms tab
    // Long column names in two lines (table headers understand simple HTML). NOTE: Swing takes the height of the
    // header from the FIRST column, so the first column needs two lines too
    private final DefaultTableModel questionnairesModel = readOnlyTableModel(twoLines("Date", "sent"), twoLines("Motor", "tics"),
            twoLines("Vocal", "tics"), twoLines("Tic", "severity"), twoLines("Muscle", "tension"),
            twoLines("Premonitory", "urge"), "Stress", "Fatigue", twoLines("Daily-life", "interference"));

    private final JLabel statusLabel = new JLabel(" ");

    // Data shown now
    private Patient currentPatient;
    private List<MonitoringSession> currentSessions = new ArrayList<>();
    private List<SignsAndSymptoms> currentQuestionnaires = new ArrayList<>();

    /**
     * @param doctor        the logged-in doctor
     * @param doctorActions controller called by the buttons
     */
    public MainPanelDoctor(Doctor doctor, DoctorActions doctorActions) {
        this.doctorActions = doctorActions;

        setLayout(new BorderLayout(0, 15));
        setBackground(BG_COLOR);
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        add(createHeader(), BorderLayout.NORTH);

        JPanel mainArea = new JPanel(new BorderLayout(15, 0));
        mainArea.setBackground(BG_COLOR);
        mainArea.add(createSidebar(doctor), BorderLayout.WEST);
        mainArea.add(createCenter(), BorderLayout.CENTER);
        add(mainArea, BorderLayout.CENTER);

        setUpListeners();
        clearSessionDetails();
    }

    // Methods called by the controller (always on the Event Dispatch Thread)

    /**
     * Shows the list of patients. The selected patient stays selected (by ID) without downloading his/her data again.
     */
    public void showPatients(List<Patient> patients) {
        int selectedID = (currentPatient != null) ? currentPatient.getPatientID() : -1;
        updatingList = true;
        try {
            patientListModel.clear();
            int indexToSelect = -1;
            for (int i = 0; i < patients.size(); i++) {
                patientListModel.addElement(patients.get(i));
                if (patients.get(i).getPatientID() == selectedID) {
                    indexToSelect = i;
                }
            }
            if (indexToSelect >= 0) {
                patientList.setSelectedIndex(indexToSelect);
            } else {
                // The selected patient is not in the list any more (for example, he/she chose another doctor)
                currentPatient = null;
                showEmptyMessage(patients.isEmpty()
                        ? "No patients have chosen you yet. Patients choose their doctor in the TicTrack patient application."
                        : "Select a patient on the left to see the questionnaires and the recordings that he/she sent.");
            }
        } finally {
            updatingList = false;
        }
        patientsTitleLabel.setText("My patients (" + patients.size() + ")");
    }

    /**
     * Shows the questionnaires and the monitoring sessions of one patient. If a session was selected, it stays
     * selected (by ID), so the doctor does not lose his/her place after saving a comment.
     */
    public void showPatientRecords(Patient patient, List<SignsAndSymptoms> questionnaires, List<MonitoringSession> sessions) {
        int selectedSessionID = (currentPatient != null && currentPatient.getPatientID() == patient.getPatientID()
                && getSelectedSession() != null) ? getSelectedSession().getMonitoringSessionID() : -1;
        currentPatient = patient;
        currentQuestionnaires = new ArrayList<>(questionnaires);
        currentSessions = new ArrayList<>(sessions);

        patientNameLabel.setText(patient.getFullName());
        patientInfoLabel.setText(describePatient(patient));

        sessionsModel.setRowCount(0);
        int rowToSelect = sessions.isEmpty() ? -1 : 0;
        for (int i = 0; i < sessions.size(); i++) {
            MonitoringSession session = sessions.get(i);
            sessionsModel.addRow(new Object[]{session.getMonitoringSessionID(), formatDateTime(session),
                    formatDuration(session.getDurationSeconds()), formatSignals(session.getSignalMeasured()),
                    formatState(session.getMonitoringState()), feedbackStatus(session)});
            if (session.getMonitoringSessionID() == selectedSessionID) {
                rowToSelect = i;
            }
        }
        questionnairesModel.setRowCount(0);
        for (SignsAndSymptoms q : questionnaires) {
            questionnairesModel.addRow(new Object[]{q.getReportedAt() == null ? "-" : q.getReportedAt().format(DATE_TIME),
                    yesNo(q.getHasMotorTics()), yesNo(q.getHasVocalTics()), level(q.getTicSeverityLevel()),
                    yesNo(q.getHasMuscleTension()), yesNo(q.getHasPremonitoryUrge()), level(q.getStressLevel()),
                    level(q.getFatigueLevel()), level(q.getDailyLifeInterferenceLevel())});
        }
        tabs.setTitleAt(0, "Monitoring sessions (" + sessions.size() + ")");
        tabs.setTitleAt(1, "Signs and symptoms (" + questionnaires.size() + ")");

        if (rowToSelect >= 0) {
            sessionsTable.setRowSelectionInterval(rowToSelect, rowToSelect); // the listener shows the details
        } else {
            clearSessionDetails();
        }
        centerLayout.show(centerPanel, DETAILS);
    }

    /** Shows "Loading..." while the controller is waiting for the server */
    public void setBusy(boolean busy) {
        statusLabel.setText(busy ? "Loading..." : " ");
        refreshButton.setEnabled(!busy);
    }

    // Building the panel

    private JPanel createHeader() {
        JPanel header = whiteBox(new BorderLayout());
        header.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDER_COLOR),
                BorderFactory.createEmptyBorder(12, 15, 12, 15)));
        header.add(logo(140), BorderLayout.WEST);

        JLabel titleLabel = title("DOCTOR DASHBOARD", 24);
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        header.add(titleLabel, BorderLayout.CENTER);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        right.setBackground(Color.WHITE);
        statusLabel.setForeground(ACCENT_BLUE);
        statusLabel.setFont(new Font("Arial", Font.BOLD, 12));
        right.add(statusLabel);
        JButton logOutButton = coloredButton("Log out", PRIMARY_BLUE);
        logOutButton.setFont(new Font("Arial", Font.BOLD, 14));
        logOutButton.setPreferredSize(new Dimension(110, 36));
        logOutButton.addActionListener(e -> doctorActions.logout());
        right.add(logOutButton);
        // GridBagLayout keeps the button with its own height (BorderLayout would stretch it to the header height)
        JPanel rightHolder = new JPanel(new GridBagLayout());
        rightHolder.setBackground(Color.WHITE);
        rightHolder.add(right);
        header.add(rightHolder, BorderLayout.EAST);
        return header;
    }

    private JPanel createSidebar(Doctor doctor) {
        JPanel sidebar = new JPanel(new BorderLayout(0, 15));
        sidebar.setBackground(BG_COLOR);
        sidebar.setPreferredSize(new Dimension(270, 0));

        // My account
        JPanel account = whiteBox(null);
        account.setLayout(new BoxLayout(account, BoxLayout.Y_AXIS));
        account.add(title("My account", 16));
        account.add(Box.createVerticalStrut(8));
        JLabel nameLabel = new JLabel(doctor.getDisplayName());
        nameLabel.setFont(new Font("Arial", Font.BOLD, 13));
        account.add(nameLabel);
        account.add(grayLabel(prettyName(doctor.getDoctorSpecialty().name())));
        account.add(grayLabel(doctor.getEmail()));
        sidebar.add(account, BorderLayout.NORTH);

        // My patients
        JPanel patients = whiteBox(new BorderLayout(0, 10));
        patients.add(patientsTitleLabel, BorderLayout.NORTH);
        patientList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        patientList.setCellRenderer(new PatientCellRenderer());
        patientList.setFixedCellHeight(46);
        JScrollPane listScroll = new JScrollPane(patientList);
        listScroll.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));
        patients.add(listScroll, BorderLayout.CENTER);
        patients.add(refreshButton, BorderLayout.SOUTH);
        sidebar.add(patients, BorderLayout.CENTER);
        return sidebar;
    }

    private JPanel createCenter() {
        centerPanel.setBackground(BG_COLOR);

        // Card 1: message when no patient is selected
        JPanel emptyPanel = whiteBox(new BorderLayout());
        emptyLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        emptyLabel.setForeground(TEXT_GRAY);
        emptyPanel.add(emptyLabel, BorderLayout.CENTER);
        centerPanel.add(emptyPanel, EMPTY);

        // Card 2: details of the selected patient
        JPanel details = new JPanel(new BorderLayout(0, 10));
        details.setBackground(BG_COLOR);
        JPanel patientHeader = whiteBox(new GridLayout(2, 1, 0, 4));
        patientInfoLabel.setFont(new Font("Arial", Font.PLAIN, 13));
        patientInfoLabel.setForeground(TEXT_GRAY);
        patientHeader.add(patientNameLabel);
        patientHeader.add(patientInfoLabel);
        details.add(patientHeader, BorderLayout.NORTH);

        tabs.setFont(new Font("Arial", Font.BOLD, 12));
        tabs.addTab("Monitoring sessions", createSessionsTab());
        tabs.addTab("Signs and symptoms", createQuestionnairesTab());
        details.add(tabs, BorderLayout.CENTER);
        centerPanel.add(details, DETAILS);
        return centerPanel;
    }

    private JPanel createSessionsTab() {
        JPanel tab = new JPanel(new BorderLayout(0, 10));
        tab.setBackground(BG_COLOR);
        tab.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));

        styleTable(sessionsTable);
        sessionsTable.getColumnModel().getColumn(0).setPreferredWidth(60);
        sessionsTable.getColumnModel().getColumn(1).setPreferredWidth(130);
        sessionsTable.getColumnModel().getColumn(5).setCellRenderer(new FeedbackStatusRenderer());
        tab.add(new JScrollPane(sessionsTable), BorderLayout.CENTER);

        // Details of the selected session
        JPanel sessionBox = whiteBox(new BorderLayout(0, 10));
        sessionBox.setPreferredSize(new Dimension(0, 250));

        JPanel titleRow = new JPanel(new BorderLayout());
        titleRow.setBackground(Color.WHITE);
        titleRow.add(sessionTitleLabel, BorderLayout.CENTER);
        JPanel signalButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        signalButtons.setBackground(Color.WHITE);
        signalButtons.add(showEcgButton);
        signalButtons.add(showEmgButton);
        titleRow.add(signalButtons, BorderLayout.EAST);
        sessionBox.add(titleRow, BorderLayout.NORTH);

        JPanel columns = new JPanel(new GridLayout(1, 2, 15, 0));
        columns.setBackground(Color.WHITE);

        JPanel questionnaireColumn = new JPanel(new BorderLayout(0, 6));
        questionnaireColumn.setBackground(Color.WHITE);
        questionnaireColumn.add(fieldLabel("Questionnaire filled in before this monitoring"), BorderLayout.NORTH);
        questionnaireLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        questionnaireLabel.setVerticalAlignment(SwingConstants.TOP);
        questionnaireColumn.add(questionnaireLabel, BorderLayout.CENTER);
        columns.add(questionnaireColumn);

        JPanel commentColumn = new JPanel(new BorderLayout(0, 6));
        commentColumn.setBackground(Color.WHITE);
        commentColumn.add(fieldLabel("Clinical note for the patient's record"), BorderLayout.NORTH);
        commentArea.setLineWrap(true);
        commentArea.setWrapStyleWord(true);
        commentArea.setFont(new Font("Arial", Font.PLAIN, 13));
        commentColumn.add(new JScrollPane(commentArea), BorderLayout.CENTER);
        JPanel commentBottom = new JPanel(new BorderLayout(10, 0));
        commentBottom.setBackground(Color.WHITE);
        commentInfoLabel.setFont(new Font("Arial", Font.ITALIC, 11));
        commentInfoLabel.setForeground(TEXT_GRAY);
        counterLabel.setFont(new Font("Arial", Font.PLAIN, 11));
        counterLabel.setForeground(TEXT_GRAY);
        JPanel commentTexts = new JPanel(new GridLayout(2, 1));
        commentTexts.setBackground(Color.WHITE);
        commentTexts.add(commentInfoLabel);
        commentTexts.add(counterLabel);
        commentBottom.add(commentTexts, BorderLayout.CENTER);
        commentBottom.add(saveCommentButton, BorderLayout.EAST);
        commentColumn.add(commentBottom, BorderLayout.SOUTH);
        columns.add(commentColumn);

        sessionBox.add(columns, BorderLayout.CENTER);
        tab.add(sessionBox, BorderLayout.SOUTH);
        return tab;
    }

    private JPanel createQuestionnairesTab() {
        JPanel tab = new JPanel(new BorderLayout(0, 8));
        tab.setBackground(BG_COLOR);
        tab.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
        JTable questionnairesTable = new JTable(questionnairesModel);
        styleTable(questionnairesTable);
        questionnairesTable.getColumnModel().getColumn(0).setPreferredWidth(130);
        questionnairesTable.getColumnModel().getColumn(8).setPreferredWidth(110);
        tab.add(new JScrollPane(questionnairesTable), BorderLayout.CENTER);
        tab.add(paragraph("Levels from 1 (low) to 5 (high), as reported by the patient before each monitoring. "
                + "The newest questionnaire is the first one.", 600), BorderLayout.SOUTH);
        return tab;
    }

    private void setUpListeners() {
        // selecting a patient downloads his/her data (only when the doctor clicks, not when the program selects)
        patientList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && !updatingList) {
                Patient patient = patientList.getSelectedValue();
                if (patient != null) {
                    doctorActions.selectPatient(patient);
                }
            }
        });
        refreshButton.addActionListener(e -> doctorActions.refreshPatients());

        sessionsTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                MonitoringSession session = getSelectedSession();
                if (session == null) {
                    clearSessionDetails();
                } else {
                    showSessionDetails(session);
                }
            }
        });

        showEcgButton.addActionListener(e -> showSignalOfSelectedSession(SignalMeasured.ECG));
        showEmgButton.addActionListener(e -> showSignalOfSelectedSession(SignalMeasured.EMG));
        saveCommentButton.addActionListener(e -> {
            MonitoringSession session = getSelectedSession();
            if (session != null) {
                doctorActions.saveFeedback(session, commentArea.getText());
            }
        });

        // characters counter of the comment (the server accepts at most 2000)
        commentArea.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                updateCounter();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                updateCounter();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                updateCounter();
            }
        });
    }

    // selected session

    private MonitoringSession getSelectedSession() {
        int row = sessionsTable.getSelectedRow();
        return (row >= 0 && row < currentSessions.size()) ? currentSessions.get(row) : null;
    }

    private void showSignalOfSelectedSession(SignalMeasured signal) {
        MonitoringSession session = getSelectedSession();
        if (session != null) {
            doctorActions.showSignal(session, signal);
        }
    }

    private void showSessionDetails(MonitoringSession session) {
        sessionTitleLabel.setText("Session " + session.getMonitoringSessionID() + "  |  " + formatDateTime(session)
                + "  |  " + formatDuration(session.getDurationSeconds()) + "  |  "
                + formatSignals(session.getSignalMeasured()) + "  |  " + formatState(session.getMonitoringState()));
        questionnaireLabel.setText(describeQuestionnaire(findQuestionnaire(session.getSignsAndSymptomsID())));

        showEcgButton.setEnabled(session.isEcgSignalReceived());
        showEmgButton.setEnabled(session.isEmgSignalReceived());
        showEcgButton.setToolTipText(session.isEcgSignalReceived() ? "Download and draw the ECG of this session"
                : "The server has no ECG of this session");
        showEmgButton.setToolTipText(session.isEmgSignalReceived() ? "Download and draw the EMG of this session"
                : "The server has no EMG of this session");

        commentArea.setEnabled(true);
        commentArea.setText(session.hasFeedback() ? session.getDoctorFeedback() : "");
        commentArea.setCaretPosition(0);
        saveCommentButton.setEnabled(true);
        commentInfoLabel.setText(session.hasFeedback() && session.getFeedbackTime() != null
                ? "Saved on " + session.getFeedbackTime().format(DATE_TIME) : "No comment yet");
        updateCounter();
    }

    private void clearSessionDetails() {
        sessionTitleLabel.setText("Select a monitoring session in the table");
        questionnaireLabel.setText("");
        showEcgButton.setEnabled(false);
        showEmgButton.setEnabled(false);
        commentArea.setText("");
        commentArea.setEnabled(false);
        saveCommentButton.setEnabled(false);
        commentInfoLabel.setText(" ");
        counterLabel.setText(" ");
    }

    private void updateCounter() {
        int length = commentArea.getText().trim().length();
        counterLabel.setText(length + " / " + DoctorProtocol.MAX_FEEDBACK_LENGTH + " characters");
        counterLabel.setForeground(length > DoctorProtocol.MAX_FEEDBACK_LENGTH ? RED : TEXT_GRAY);
    }

    private void showEmptyMessage(String message) {
        emptyLabel.setText("<html><div style='text-align:center;width:420px'>" + message + "</div></html>");
        centerLayout.show(centerPanel, EMPTY);
    }

    private SignsAndSymptoms findQuestionnaire(int signsAndSymptomsID) {
        for (SignsAndSymptoms questionnaire : currentQuestionnaires) {
            if (questionnaire.getSignsAndSymptomsID() == signsAndSymptomsID) {
                return questionnaire;
            }
        }
        return null;
    }

    // Texts shown to the doctor

    private static String describePatient(Patient patient) {
        String gender = patient.getGender() == null ? "" : prettyName(patient.getGender().name()) + "  |  ";
        String age = patient.getDateOfBirth() == null ? "" : patient.getAge() + " years (born "
                + patient.getDateOfBirth().format(DATE) + ")  |  ";
        return gender + age + patient.getEmail() + "  |  " + patient.getPhoneNumber();
    }

    private static String describeQuestionnaire(SignsAndSymptoms q) {
        if (q == null) {
            return "<html><i>The questionnaire of this session was not found.</i></html>";
        }
        String date = q.getReportedAt() == null ? "" : " (sent on " + q.getReportedAt().format(DATE_TIME) + ")";
        return "<html><table cellpadding='1'>"
                + "<tr><td colspan='2'><i>Questionnaire " + q.getSignsAndSymptomsID() + date + "</i></td></tr>"
                + row("Motor tics", yesNo(q.getHasMotorTics())) + row("Vocal tics", yesNo(q.getHasVocalTics()))
                + row("Tic severity", level(q.getTicSeverityLevel()))
                + row("Muscle tension", yesNo(q.getHasMuscleTension()))
                + row("Premonitory urge", yesNo(q.getHasPremonitoryUrge()))
                + row("Stress", level(q.getStressLevel())) + row("Fatigue", level(q.getFatigueLevel()))
                + row("Daily-life interference", level(q.getDailyLifeInterferenceLevel()))
                + "</table></html>";
    }

    private static String row(String name, String value) {
        return "<tr><td>" + name + ":</td><td><b>" + value + "</b></td></tr>";
    }

    private static String formatDateTime(MonitoringSession session) {
        return session.getStartTime() == null ? "-" : session.getStartTime().format(DATE_TIME);
    }

    static String formatDuration(long seconds) {
        if (seconds < 0) {
            return "-";
        }
        long minutes = seconds / 60;
        long rest = seconds % 60;
        if (minutes == 0) {
            return rest + " s";
        }
        return rest == 0 ? minutes + " min" : minutes + " min " + rest + " s";
    }

    static String formatSignals(SignalMeasured signal) {
        if (signal == null) {
            return "-";
        }
        return switch (signal) {
            case ECG -> "ECG";
            case EMG -> "EMG";
            case BOTH -> "ECG + EMG";
            case NONE -> "-";
        };
    }

    static String formatState(MonitoringState state) {
        if (state == null) {
            return "-";
        }
        return switch (state) {
            case PENDING_MONITORING -> "Not started";
            case IN_PROGRESS_MONITORING -> "Recording";
            case PENDING_SUBMISSION -> "Sending signals";
            case COMPLETED_MONITORING -> "Completed";
            case FAILED_MONITORING -> "Failed";
            case CANCELLED_MONITORING -> "Cancelled";
        };
    }

    private static String feedbackStatus(MonitoringSession session) {
        if (session.hasFeedback()) {
            return "Done";
        }
        return session.isWaitingForFeedback() ? "To review" : "-";
    }

    private static String twoLines(String first, String second) {
        return "<html><center>" + first + "<br>" + second + "</center></html>";
    }

    private static String yesNo(boolean value) {
        return value ? "Yes" : "No";
    }

    private static String level(int value) {
        return value + " / 5";
    }

    /** NEUROLOGY -> Neurology, GENERAL_PRACTICE -> General practice */
    private static String prettyName(String enumName) {
        String text = enumName.replace('_', ' ').toLowerCase();
        return Character.toUpperCase(text.charAt(0)) + text.substring(1);
    }

    private static JLabel grayLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Arial", Font.PLAIN, 12));
        label.setForeground(TEXT_GRAY);
        return label;
    }

    private static DefaultTableModel readOnlyTableModel(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // the doctor reads the data here; only the comment can be written
            }
        };
    }

    private static void styleTable(JTable table) {
        table.setRowHeight(24);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        table.setFont(new Font("Arial", Font.PLAIN, 12));
        table.setFillsViewportHeight(true);
    }

    /** Two lines for each patient: name, and age + sessions + how many sessions are waiting for a comment */
    private static class PatientCellRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected,
                                                      boolean cellHasFocus) {
            super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            if (value instanceof Patient patient) {
                int sessions = patient.getMonitoringSessionList().size();
                int toReview = patient.countSessionsWaitingForFeedback();
                String secondLine = (patient.getAge() >= 0 ? patient.getAge() + " years, " : "") + sessions
                        + (sessions == 1 ? " session" : " sessions");
                String badge = toReview > 0 ? "&nbsp;&nbsp;<font color='#c46e00'><b>" + toReview + " to review</b></font>" : "";
                setText("<html><b>" + patient.getSurname() + ", " + patient.getName() + "</b><br>"
                        + "<font color='#646e78'>" + secondLine + "</font>" + badge + "</html>");
                setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
            }
            return this;
        }
    }

    /** "To review" in orange and "Done" in green in the Comment column */
    private static class FeedbackStatusRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            if (!isSelected) {
                setForeground("To review".equals(value) ? ORANGE : "Done".equals(value) ? GREEN : TEXT_GRAY);
            }
            setFont(getFont().deriveFont(Font.BOLD));
            return this;
        }
    }
}
