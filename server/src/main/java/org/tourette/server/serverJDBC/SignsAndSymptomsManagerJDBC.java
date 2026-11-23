package org.tourette.server.serverJDBC;

import org.tourette.common.exceptions.StorageException;
import org.tourette.common.model.SignsAndSymptoms;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SignsAndSymptomsManagerJDBC {
    private final ConnectionManagerJDBC connection;

    public SignsAndSymptomsManagerJDBC(ConnectionManagerJDBC connection) {
        this.connection = connection;
    }

    /**
     * Inserts a new "signs and symptoms" questionnaire into the database.
     */
    public boolean insertSignsAndSymptoms(int patientID, boolean hasMotorTics, boolean hasVocalTics, int ticSeverityLevel, boolean hasMuscleTension,
                                          boolean hasPremonitoryUrge, int stressLevel, int fatigueLevel, int dailyLifeInterferenceLevel) throws StorageException {
        String sql = "INSERT INTO signs_and_symptoms (patient_id, has_motor_tics, has_vocal_tics, tic_severity_level, "+
                "has_muscle_tension, has_premonitory_urge, stress_level, fatigue_level, " +
                "daily_life_interference_level) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = connection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, patientID);
            pstmt.setBoolean(2, hasMotorTics);
            pstmt.setBoolean(3, hasVocalTics);
            pstmt.setInt(4, ticSeverityLevel);
            pstmt.setBoolean(5, hasMuscleTension);
            pstmt.setBoolean(6, hasPremonitoryUrge);
            pstmt.setInt(7, stressLevel);
            pstmt.setInt(8, fatigueLevel);
            pstmt.setInt(9, dailyLifeInterferenceLevel);


            int affectedRows = pstmt.executeUpdate();
            // TODO SHOULD WE SEND BACK THE CREATED OBJECT WITH THE ASSIGNED IDs? / call the setter for the ID?
            return affectedRows > 0;

        } catch (SQLException e) {
            throw new StorageException("Error inserting \"signs and symptoms\" questionnaire for patient ID: " + patientID, e);
        }
    }

    /**
     * Retrieves a specific "signs and symptoms" questionnaire using its primary key.
     */
    public SignsAndSymptoms getSignsAndSymptomsByID(int signsAndSymptomsID) throws StorageException {
        String sql = "SELECT * FROM signs_and_symptoms WHERE symptom_id = ?";

        try (Connection conn = connection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, signsAndSymptomsID);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToSignsAndSymptoms(rs);
                }
            }
        } catch (SQLException e) {
            throw new StorageException("Error fetching \"signs and symptoms\" questionnaire with ID: " + signsAndSymptomsID, e);
        }
        return null;
    }

    /**
     * Retrieves all "signs and symptoms" questionnaire associated with a specific patient.
     */
    public List<SignsAndSymptoms> getSignsAndSymptomsByPatientId(int patientID) throws StorageException {
        List<SignsAndSymptoms> sessions = new ArrayList<>();
        String sql = "SELECT * FROM signs_and_symptoms WHERE patient_id = ?";

        try (Connection conn = connection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, patientID);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    sessions.add(mapResultSetToSignsAndSymptoms(rs));
                }
            }
        } catch (SQLException e) {
            throw new StorageException("Error retrieving \"signs and symptoms\" questionnaire for patient ID: " + patientID, e);
        }
        return sessions;
    }


    /**
     * Deletes a specific "signs and symptoms" questionnaire using its primary key.
     */
    public boolean deleteSignsAndSymptoms(int signsAndSymptomsID) throws StorageException {
        String sql = "DELETE FROM signs_and_symptoms WHERE signs_and_symptoms_id = ?";

        try (Connection conn = connection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, signsAndSymptomsID);

            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;

        } catch (SQLException e) {
            throw new StorageException("Error deleting \"signs and symptoms\" questionnaire with ID: " + signsAndSymptomsID, e);
        }
    }

    /**
     * Helper method to map a ResultSet row into a SignsAndSymptoms POJO.
     */
    private SignsAndSymptoms mapResultSetToSignsAndSymptoms(ResultSet rs) throws SQLException {
        int signsAndSymptomsID = rs.getInt("symptom_id");

        boolean hasMotorTics = rs.getInt("has_motor_tics") == 1;
        boolean hasVocalTics = rs.getInt("has_vocal_tics") == 1;
        int ticSeverityLevel = rs.getInt("tic_severity_level");
        boolean hasMuscleTension = rs.getInt("has_muscle_tension") == 1;
        boolean hasPremonitoryUrge = rs.getInt("has_premonitory_urge") == 1;
        int stressLevel = rs.getInt("stress_level");
        int fatigueLevel = rs.getInt("fatigue_level");
        int dailyLifeInterferenceLevel = rs.getInt("daily_life_interference_level");

        return new SignsAndSymptoms(signsAndSymptomsID, hasMotorTics, hasVocalTics, ticSeverityLevel, hasMuscleTension, hasPremonitoryUrge,
                stressLevel, fatigueLevel,dailyLifeInterferenceLevel);
    }
}