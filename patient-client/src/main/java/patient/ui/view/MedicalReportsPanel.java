package patient.ui.view;

import patient.model.MonitoringSession;
import patient.ui.PatientActions;

import java.util.List;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class MedicalReportsPanel extends JPanel {
    private final Color PRIMARY_BLUE = new Color(11, 60, 93);   // Deep navy
    private final Color ACCENT_BLUE = new Color(29, 138, 201);  // Bright teal-blue
    private final Color BG_COLOR = new Color(245, 247, 250);    // Soft gray-blue

    private JButton backButton;
    private JButton seeAllReportsButton;
    private JTable reportsTable;

    private PatientActions patientActions;
    private List<MonitoringSession> monitoringSessions;

    public MedicalReportsPanel(List<MonitoringSession> monitoringSessions, PatientActions patientActions) {
        this.monitoringSessions = monitoringSessions;
        this.patientActions = patientActions;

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

        // Set the table's workspace
        setTablePanel(containerCard);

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

    private void setTablePanel(JPanel containerCard) {
        JLabel instructionLabel = new JLabel("Review your past monitoring sessions and generate PDF reports:");
        instructionLabel.setFont(new Font("Arial", Font.BOLD, 14));
        instructionLabel.setForeground(PRIMARY_BLUE);
        containerCard.add(instructionLabel, BorderLayout.NORTH);

        // Define Table Columns
        String[] columnNames = {
                "Session ID", "Date", "Start Time", "End Time", "State", "Signals Measured", " "
        };

        // Generate an empty table model
        DefaultTableModel tableModel = new DefaultTableModel(columnNames, monitoringSessions.size()){
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 6 && monitoringSessions != null && !monitoringSessions.isEmpty();
                // we only allow to click on the sixth column if the list of monitoring sessions has sessions
            }
        };

        // We populate the table
        if(monitoringSessions != null && !monitoringSessions.isEmpty()) {
            for(MonitoringSession monitoringSession : monitoringSessions) {
                tableModel.addRow(new Object[]{
                        monitoringSession.getMonitoringSessionID(),
                        monitoringSession.getStartTime().toLocalDate(),
                        monitoringSession.getStartTime(),
                        monitoringSession.getEndTime(),
                        "ECG & EMG",
                        "See as PDF"

                });
            }
        } else {
            tableModel.addRow(new Object[]{"-", "No sessions recorded", "-", "-", "-", "-", "-"});
        }

        reportsTable = new JTable(tableModel);
        reportsTable.setFont(new Font("Arial", Font.BOLD, 12));
        reportsTable.setRowHeight(35);
        reportsTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        reportsTable.getTableHeader().setForeground(PRIMARY_BLUE);
        reportsTable.setSelectionBackground(new Color(220, 252, 255));

        // TODO CONTINUE HERE
    }
}
