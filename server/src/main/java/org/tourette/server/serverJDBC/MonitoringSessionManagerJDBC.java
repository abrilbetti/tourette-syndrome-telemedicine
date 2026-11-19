package org.tourette.server.serverJDBC;

import org.tourette.common.exceptions.StorageException;
import org.tourette.common.model.MonitoringSession;
import org.tourette.common.model.enums.MonitoringState;
import org.tourette.common.model.enums.SignalMeasured;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class MonitoringSessionManagerJDBC {
    private final ConnectionManagerJDBC connection;

    public MonitoringSessionManagerJDBC(ConnectionManagerJDBC connection) {
        this.connection = connection;
    }

    /**
     * Inserts a new monitoring session into the database.
     * Uses a composite primary key consisting of patient_id and signs_and_symptoms_id.
     */
    public boolean insertSession(int patientID, int signsAndSymptomsId, LocalDateTime startTime, MonitoringState state, SignalMeasured signalMeasured) throws StorageException {
        String sql = "INSERT INTO monitoring_sessions (patient_id, signs_and_symptoms_id, start_time, state, signal_measured) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = connection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, patientID);
            pstmt.setInt(2, signsAndSymptomsId);
            pstmt.setString(3, startTime != null ? startTime.toString() : LocalDateTime.now().toString());
            pstmt.setString(4, state != null ? state.name() : null);
            pstmt.setString(5, signalMeasured != null ? signalMeasured.name() : null);

            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;

        } catch (SQLException e) {
            throw new StorageException("Error inserting monitoring session for patient ID: " + patientID, e);
        }
    }

    /**
     * Retrieves a specific monitoring session using the composite primary key (patientID + signsAndSymptomsId).
     */
    public MonitoringSession getSessionByCompositeKey(int patientID, int signsAndSymptomsId) throws StorageException {
        String sql = "SELECT * FROM monitoring_sessions WHERE patient_id = ? AND signs_and_symptoms_id = ?";

        try (Connection conn = connection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, patientID);
            pstmt.setInt(2, signsAndSymptomsId);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToMonitoringSession(rs);
                }
            }
        } catch (SQLException e) {
            throw new StorageException("Error fetching monitoring session for patient ID: " + patientID, e);
        }
        return null;
    }

    /**
     * Retrieves all monitoring sessions associated with a specific patient.
     */
    public List<MonitoringSession> getSessionsByPatientId(int patientID) throws StorageException {
        List<MonitoringSession> sessions = new ArrayList<>();
        String sql = "SELECT * FROM monitoring_sessions WHERE patient_id = ?";

        try (Connection conn = connection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, patientID);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    sessions.add(mapResultSetToMonitoringSession(rs));
                }
            }
        } catch (SQLException e) {
            throw new StorageException("Error retrieving sessions for patient ID: " + patientID, e);
        }
        return sessions;
    }

    /**
     * Updates the end time and state of an active monitoring session.
     */
    public boolean concludeSession(int patientID, int signsAndSymptomsID, LocalDateTime endTime, MonitoringState newState) throws StorageException {
        String sql = "UPDATE monitoring_sessions SET end_time = ?, state = ? WHERE patient_id = ? AND signs_and_symptoms_id = ?";

        try (Connection conn = connection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, endTime != null ? endTime.toString() : LocalDateTime.now().toString());
            pstmt.setString(2, newState != null ? newState.name() : null);
            pstmt.setInt(3, patientID);
            pstmt.setInt(4, signsAndSymptomsID);

            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;

        } catch (SQLException e) {
            throw new StorageException("Error concluding monitoring session for patient ID: " + patientID, e);
        }
    }

    /**
     * Deletes a specific monitoring session using the composite primary key.
     */
    public boolean deleteSession(int patientID, int signsAndSymptomsID) throws StorageException {
        String sql = "DELETE FROM monitoring_sessions WHERE patient_id = ? AND signs_and_symptoms_id = ?";

        try (Connection conn = connection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, patientID);
            pstmt.setInt(2, signsAndSymptomsID);

            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;

        } catch (SQLException e) {
            throw new StorageException("Error deleting monitoring session for patient ID: " + patientID, e);
        }
    }

    /**
     * Helper method to map a ResultSet row into a MonitoringSession POJO, handling enums and dates.
     */
    private MonitoringSession mapResultSetToMonitoringSession(ResultSet rs) throws SQLException {
        int patientId = rs.getInt("patient_id");
        int signsAndSymptomsId = rs.getInt("signs_and_symptoms_id");

        String startTimeStr = rs.getString("start_time");
        LocalDateTime startTime = (startTimeStr != null && !startTimeStr.isEmpty()) ? LocalDateTime.parse(startTimeStr) : null;

        String endTimeStr = rs.getString("end_time");
        LocalDateTime endTime = (endTimeStr != null && !endTimeStr.isEmpty()) ? LocalDateTime.parse(endTimeStr) : null;

        MonitoringState state = MonitoringState.valueOf(rs.getString("state"));

        SignalMeasured signalMeasured = SignalMeasured.valueOf(rs.getString("signal_measured"));

        // Ensure this matches your MonitoringSession POJO constructor parameter order
        return new MonitoringSession(patientId, signsAndSymptomsId, startTime, endTime, state, signalMeasured, signsAndSymptomsId);
    }
}