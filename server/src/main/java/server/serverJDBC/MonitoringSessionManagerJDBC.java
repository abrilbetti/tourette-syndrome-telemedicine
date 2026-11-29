package server.serverJDBC;

import server.exceptions.StorageException;
import server.model.MonitoringSession;
import server.model.enums.MonitoringState;
import server.model.enums.SignalMeasured;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class MonitoringSessionManagerJDBC {
    private final ConnectionManagerJDBC connection;

    public MonitoringSessionManagerJDBC(ConnectionManagerJDBC connection) {
        this.connection = connection;
    }

    /**
     * Inserts a new monitoring session into the database.
     * @param monitoringSession MonitoringSession object to be inserted to the DB.
     * @throws StorageException if there was any problem.
     */
    public boolean insertMonitoringSession(MonitoringSession monitoringSession) throws StorageException {
        // Guard clauses
        Objects.requireNonNull(monitoringSession, "The monitoring session cannot be null");
        if(monitoringSession.getMonitoringSessionID() != null){
            throw new IllegalArgumentException("The monitoring session already has an ID");
        }

        // Insert the information that we have until now
        String sql = "INSERT INTO monitoring_sessions (patient_id, signs_and_symptoms_id, start_time, end_time, state, signal_measured) VALUES (?, ?, ?, ?, ?, ?)";
        // TODO SHOULD WE INSERT ALSO THE ENDTIME--> if yes, add: pstmt.setString(4, monitoringSession.getEndTime() != null ? monitoringSession.getEndTime().toString() : LocalDateTime.now().toString());
        // and lower the numbers of the next lines from 4 to 5 and 6 to 5 --> of the MonitoringState and SignalMeasures attributes.

        // We create the monitoring session record (row) and retrieve from the database the automatically-generated id
        try (Connection conn = connection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

            pstmt.setInt(1, monitoringSession.getPatientID());
            pstmt.setObject(2, monitoringSession.getSignsAndSymptomsID());
            pstmt.setString(3, monitoringSession.getStartTime() != null ? monitoringSession.getStartTime().toString() : LocalDateTime.now().toString());
            // The patient app records first and submits afterwards, so the end time is already known here
            pstmt.setString(4, monitoringSession.getEndTime() != null ? monitoringSession.getEndTime().toString() : null);
            pstmt.setString(5, monitoringSession.getMonitoringState() != null ? monitoringSession.getMonitoringState().name() : null);
            pstmt.setString(6, monitoringSession.getSignalMeasured() != null ? monitoringSession.getSignalMeasured().name() : null);

            // We execute the INSERT operation making use of the method "executeUpdate" and obtain the amount of rows that were changed when executing the query
            int affectedRows = pstmt.executeUpdate();
            // TODO SHOULD WE SEND BACK THE CREATED OBJECT WITH THE ASSIGNED IDs? / call the setter for the ID?

            // If no rows were affected, then it means that the operation failed and we return false
            if(affectedRows == 0) {
                return false;
            }

            // Now, we get the generated primary key of the monitoring session (the monitoring session id, which is assigned by the database), making use of the method "getGeneratedKeys"
            try(ResultSet generatedKeys = pstmt.getGeneratedKeys()){
                if(generatedKeys.next()){
                    int generatedID = generatedKeys.getInt(1);
                    monitoringSession.setMonitoringSessionID(generatedID); // TODO IS THIS CHEATING --> SHOULD WE SEND A RESPONSE PROTOCOL ANSWER??
                    return true;
                }
            }

            throw  new StorageException("The monitoring session was inserted but no ID was returned", new SQLException("Missing generated key"));

        } catch (SQLException e) {
            throw new StorageException("Error inserting monitoring session for patient ID: " + monitoringSession.getPatientID(), e);
        }
    }

    // TODO: CHECK IF WE SHOULD HAVE insertCancelledMonitoringSession AND/OR insertFailedMonitoringSession to handle these scenarios
    // what about get methods for these scenarios?

    /**
     * Retrieves a specific monitoring session using its unique primary key.
     */
    public MonitoringSession getMonitoringSessionById(int monitoringSessionID) throws StorageException {
        String sql = "SELECT * FROM monitoring_sessions WHERE monitoring_session_id = ?";

        try (Connection conn = connection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, monitoringSessionID);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToMonitoringSession(rs);
                }
            }
        } catch (SQLException e) {
            throw new StorageException("Error fetching monitoring session ID: " + monitoringSessionID, e);
        }
        return null;
    }

    /**
     * Retrieves all monitoring sessions associated with a specific patient.
     */
    public List<MonitoringSession> getMonitoringSessionsByPatientId(int patientID) throws StorageException {
        List<MonitoringSession> sessions = new ArrayList<>();
        String sql = "SELECT * FROM monitoring_sessions WHERE patient_id = ? ORDER BY monitoring_session_id DESC";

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
     * Updates the ending time and state of a monitoring session.
     */
    // TODO CHECK IF WE NEED TO DELETE THIS METHOD
    public boolean concludeMonitoringSession(int monitoringSessionID, LocalDateTime endTime, MonitoringState newState) throws StorageException {
        String sql = "UPDATE monitoring_sessions SET end_time = ?, state = ? WHERE monitoring_session_id  = ?";

        try (Connection conn = connection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, endTime != null ? endTime.toString() : LocalDateTime.now().toString());
            pstmt.setString(2, newState != null ? newState.name() : null);
            pstmt.setInt(3, monitoringSessionID);

            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;

        } catch (SQLException e) {
            throw new StorageException("Error concluding monitoring session ID: " + monitoringSessionID, e);
        }
    }

    /**
     * Deletes a specific monitoring session using its unique primary key.
     */
    public boolean deleteMonitoringSession(int monitoringSessionID) throws StorageException {
        String sql = "DELETE FROM monitoring_sessions WHERE monitoring_session_id = ?";

        try (Connection conn = connection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, monitoringSessionID);

            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;

        } catch (SQLException e) {
            throw new StorageException("Error deleting monitoring session ID: " + monitoringSessionID, e);
        }
    }

    /**
     * Helper method to map a ResultSet row (a database row) into a MonitoringSession POJO, handling enums and dates.
     */
    private MonitoringSession mapResultSetToMonitoringSession(ResultSet rs) throws SQLException {
        int monitoringSessionID = rs.getInt("monitoring_session_id");
        int patientID = rs.getInt("patient_id");
        int signsAndSymptomsID = rs.getInt("signs_and_symptoms_id");

        String startTimeString = rs.getString("start_time");
        LocalDateTime startTime = (startTimeString != null && !startTimeString.isEmpty()) ? LocalDateTime.parse(startTimeString) : null;

        String endTimeString = rs.getString("end_time");
        LocalDateTime endTime = (endTimeString != null && !endTimeString.isEmpty()) ? LocalDateTime.parse(endTimeString) : null;

        MonitoringState monitoringState = MonitoringState.valueOf(rs.getString("state"));

        SignalMeasured signalMeasured = SignalMeasured.valueOf(rs.getString("signal_measured"));

        return new MonitoringSession(monitoringSessionID, patientID, signsAndSymptomsID, startTime, endTime, monitoringState, signalMeasured);
    }
}