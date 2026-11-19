package org.tourette.server.serverJDBC;

import org.tourette.common.exceptions.StorageException;
import org.tourette.common.model.Patient;
import org.tourette.common.model.enums.Gender;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PatientManagerJDBC {

    private ConnectionManagerJDBC connection;

    public PatientManagerJDBC(ConnectionManagerJDBC connection) {
        this.connection = connection;
    }

    /**
     * Method that inserts a patient in the database.
     * @param userID ID of the patient.
     * @param name name of the patient.
     * @param surname surname of the patient.
     * @param gender gender of the patient.
     * @param email email of the patient.
     * @param phone phone number of the patient.
     * @param dob date of birth of the patient.
     * @return a true if the patient was inserted and a false otherwise.
     * @throws StorageException if there was any problem.
     */
    public boolean insertPatient(int userID, String name, String surname, Gender gender, String email, String phone, LocalDate dob) throws StorageException {
        String sql = "INSERT INTO patients (user_id, name, surname, gender, email, phone, date_of_birth) VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = connection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userID);
            pstmt.setString(2, name);
            pstmt.setString(3, surname);
            pstmt.setString(4, gender.name());
            pstmt.setString(5, email);
            pstmt.setString(6, phone);
            pstmt.setString(7, dob != null ? dob.toString() : null);

            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;

        } catch (SQLException e) {
            throw new StorageException("Error inserting patient with user ID: " + userID, e);
        }
    }

    /**
     * Retrieves a patient from the database by their user ID.
     */
    public Patient getPatientByUserId(int userID) throws StorageException {
        String sql = "SELECT * FROM patients WHERE user_id = ?";

        try (Connection conn = connection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userID);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToPatient(rs);
                }
            }
        } catch (SQLException e) {
            throw new StorageException("Error fetching patient with user ID: " + userID, e);
        }
        return null;
    }

    /**
     * Retrieves all patients from the database.
     */
    public List<Patient> getListOfPatients() throws StorageException {
        List<Patient> patients = new ArrayList<>();
        String sql = "SELECT * FROM patients";

        try (Connection conn = connection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                patients.add(mapResultSetToPatient(rs));
            }
        } catch (SQLException e) {
            throw new StorageException("Error retrieving list of patients", e);
        }
        return patients;
    }

    /**
     * Updates a patient's phone number.
     */
    public boolean updatePhone(int userID, String newPhone) throws StorageException {
        String sql = "UPDATE patients SET phone = ? WHERE user_id = ?";

        try (Connection conn = connection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, newPhone);
            pstmt.setInt(2, userID);

            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;

        } catch (SQLException e) {
            throw new StorageException("Error updating phone for patient ID: " + userID, e);
        }
    }

    /**
     * Assigns a doctor to a patient.
     */
    public boolean assignDoctor(int patientUserID, int doctorUserID) throws StorageException {
        String sql = "UPDATE patients SET assigned_doctor_id = ? WHERE user_id = ?";

        try (Connection conn = connection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, doctorUserID);
            pstmt.setInt(2, patientUserID);

            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;

        } catch (SQLException e) {
            throw new StorageException("Error assigning doctor to patient ID: " + patientUserID, e);
        }
    }

    /**
     * Deletes a patient profile by their user ID.
     */
    public boolean deletePatientByUserId(int userID) throws StorageException {
        String sql = "DELETE FROM patients WHERE user_id = ?";

        try (Connection conn = connection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userID);
            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;

        } catch (SQLException e) {
            throw new StorageException("Error deleting patient with user ID: " + userID, e);
        }
    }


    /**
     * Updates the doctor of a patient.
     * @param doctorID the doctor's id.
     * @return true if the doctor was properly assigned to the patient.
     * @throws StorageException if the database fails updating the field.
     */
    public boolean updateAssignedDoctor(int patientID, int doctorID) throws StorageException {
        String sql = "UPDATE patients SET assigned_doctor_id = ? WHERE user_id = ?";
        try (Connection conn = connection.getConnection();
             PreparedStatement statement = conn.prepareStatement(sql)) {

            statement.setInt(1, doctorID);
            statement.setInt(2, patientID);

            return statement.executeUpdate() == 1;

        } catch (SQLException e) {
            throw new StorageException("Error assigning doctor " + doctorID + " to patient " + patientID, e);
        }
    }


    /**
     * Helper method to map a ResultSet row to a Patient POJO.
     */
    private Patient mapResultSetToPatient(ResultSet rs) throws SQLException {
        int id = rs.getInt("user_id");
        String name = rs.getString("name");
        String surname = rs.getString("surname");
        String email = rs.getString("email");

        String dobString = rs.getString("date_of_birth");
        LocalDate dob = (dobString != null && !dobString.isEmpty()) ? LocalDate.parse(dobString) : null;

        String phone = rs.getString("phone");
        Gender gender = Gender.valueOf(rs.getString("gender"));

        // Matches constructor order: (int patientID, String name, String surname, String email, LocalDate dateOfBirth, String phoneNumber, Gender gender)
        return new Patient(id, name, surname, email, dob, phone, gender);
    }
}