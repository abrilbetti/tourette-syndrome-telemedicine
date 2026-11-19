package org.tourette.server.serverJDBC;

import org.tourette.common.exceptions.StorageException;
import org.tourette.common.model.Doctor;
import org.tourette.common.model.enums.AccountStatus;
import org.tourette.common.model.enums.DoctorSpecialty;
import org.tourette.common.model.enums.Gender;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.ArrayList;


public class DoctorManagerJDBC {
    private ConnectionManagerJDBC connection;

    public DoctorManagerJDBC(ConnectionManagerJDBC connection) {
        this.connection = connection;
    }

    /**
     * Inserts a new doctor profile into the database.
     * Note: The user_id must already exist in the 'users' table due to the foreign key.
     * @param userID the user ID of the doctor.
     * @param name the name of the doctor.
     * @param surname the surname of the doctor.
     * @param email the email of the doctor.
     * @param specialty the specialty of the doctor.
     * @param gender the gender of the doctor.
     * @param status the account status of the doctor.
     * @throws StorageException if there is a problem when inserting the doctor in the DB.
     */
    public boolean insertDoctor(int userID, String name, String surname, String email, String specialty, String gender, AccountStatus status) throws StorageException {
        String sql = "INSERT INTO doctors (user_id, name, surname, email, specialty, gender, account_status) VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = connection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            conn.setAutoCommit(false); // Enable manual transaction control

            pstmt.setInt(1, userID);
            pstmt.setString(2, name);
            pstmt.setString(3, surname);
            pstmt.setString(4, email);
            pstmt.setString(5, specialty);
            pstmt.setString(6, gender);
            pstmt.setString(7, status.toString());

            int affectedRows = pstmt.executeUpdate();
            conn.commit(); // Commit transaction
            return affectedRows > 0;

        } catch (SQLException e) {
            throw new StorageException("Error inserting doctor with user ID: " + userID, e);
        }
    }

    /**
     * Retrieves a doctor profile by their user ID.
     */
    public Doctor getDoctorByUserId(int userID) throws StorageException {
        String sql = "SELECT * FROM doctors WHERE user_id = ?";

        try (Connection conn = connection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userID);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    int id = rs.getInt("id");
                    String name = rs.getString("name");
                    String surname = rs.getString("surname");
                    String email = rs.getString("email");
                    DoctorSpecialty specialty = DoctorSpecialty.valueOf(rs.getString("specialty"));
                    Gender gender = Gender.valueOf(rs.getString("gender"));
                    AccountStatus accountStatus = AccountStatus.valueOf(rs.getString("account_status"));

                    return new Doctor(id, name, surname, email, specialty, gender, accountStatus);
                }
            }
        } catch (SQLException e) {
            throw new StorageException("Error fetching doctor with user ID: " + userID, e);
        }
        return null;
    }

    /**
     * Retrieves all doctor records from the database.
     */
    public List<Doctor> getListOfDoctors() throws StorageException {
        List<Doctor> doctors = new ArrayList<>();
        String sql = "SELECT * FROM doctors";

        try (Connection conn = connection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                int id = rs.getInt("id");
                String name = rs.getString("name");
                String surname = rs.getString("surname");
                String email = rs.getString("email");
                DoctorSpecialty specialty = DoctorSpecialty.valueOf(rs.getString("specialty"));
                Gender gender = Gender.valueOf(rs.getString("gender"));
                AccountStatus accountStatus = AccountStatus.valueOf(rs.getString("account_status"));

                Doctor doctor =  new Doctor(id, name, surname, email, specialty, gender, accountStatus);
                doctors.add(doctor);
            }
        } catch (SQLException e) {
            throw new StorageException("Error retrieving list of doctors", e);
        }
        return doctors;
    }

    /**
     * Retrieves all doctor records with a specified status from the database.
     */
    public List<Doctor> getListOfDoctorsByStatus(AccountStatus status) throws StorageException {
        List<Doctor> doctors = new ArrayList<>();

        // We join the doctors table with the users table to check account_status
        String sql = """
            SELECT d.user_id, d.name, d.surname, d.email, d.specialty, d.gender 
            FROM doctors d 
            JOIN users u ON d.user_id = u.id 
            WHERE u.account_status = ?
            """;

        try (Connection conn = connection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            pstmt.setString(1, status.toString());

            while (rs.next()) {
                int id = rs.getInt("id");
                String name = rs.getString("name");
                String surname = rs.getString("surname");
                String email = rs.getString("email");
                DoctorSpecialty specialty = DoctorSpecialty.valueOf(rs.getString("specialty"));
                Gender gender = Gender.valueOf(rs.getString("gender"));
                AccountStatus accountStatus = AccountStatus.valueOf(rs.getString("account_status"));

                Doctor doctor =  new Doctor(id, name, surname, email, specialty, gender, accountStatus);
                doctors.add(doctor);
            }
        } catch (SQLException e) {
            throw new StorageException("Error retrieving list of doctors", e);
        }
        return doctors;
    }
    // TODO SEE WHAT ATTRIBUTES CAN A DOCTOR MODIFY

    /**
     * Updates a doctor's specialty.
     */
    public boolean updateSpecialty(int userID, String newSpecialty) throws StorageException {
        String sql = "UPDATE doctors SET specialty = ? WHERE user_id = ?";

        try (Connection conn = connection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            conn.setAutoCommit(false);
            pstmt.setString(1, newSpecialty);
            pstmt.setInt(2, userID);

            int affectedRows = pstmt.executeUpdate();
            conn.commit();
            return affectedRows > 0;

        } catch (SQLException e) {
            throw new StorageException("Error updating specialty for doctor ID: " + userID, e);
        }
    }

    /**
     * Marks a doctor account as APPROVED (used by the administrator)
     *
     * @return true if a pending doctor with that username was found and approved
     * @throws StorageException if the database fails
     */
    public boolean updateAccountStatusOfDoctor(int userID) throws StorageException {
        String sql = "UPDATE doctors SET account_status = 'APPROVED' "
                + "WHERE userID = ? AND account_status = 'PENDING_APPROVAL'";

        try (Connection conn = connection.getConnection();
             PreparedStatement statement = conn.prepareStatement(sql)) {

            statement.setInt(1, userID);
            return statement.executeUpdate() == 1;

        } catch (SQLException e) {
            throw new StorageException("Error updating the account status for doctor with user ID: " + userID, e);
        }
    }

    /**
     * Deletes a doctor by their user ID.
     */
    public boolean deleteDoctorByUserId(int userID) throws StorageException {
        String sql = "DELETE FROM doctors WHERE user_id = ?";

        try (Connection conn = connection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            conn.setAutoCommit(false);
            pstmt.setInt(1, userID);

            int affectedRows = pstmt.executeUpdate();
            conn.commit();
            return affectedRows > 0;

        } catch (SQLException e) {
            throw new StorageException("Error deleting doctor with user ID: " + userID, e);
        }
    }
}