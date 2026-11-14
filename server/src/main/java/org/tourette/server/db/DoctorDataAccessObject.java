package org.tourette.server.db;

import org.tourette.common.exceptions.StorageException;
import org.tourette.common.model.AccountStatus;
import org.tourette.common.model.Doctor;
import org.tourette.common.model.DoctorSpecialty;
import org.tourette.common.model.Gender;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Data Access Object of the doctors table. It joins the users table to know whether
 * each doctor has been approved by the administrator.
 * It returns the shared {@link Doctor} class of common, the same one the GUI shows.
 */
public class DoctorDataAccessObject {

    private static final String SELECT_DOCTOR = "SELECT d.user_id, d.name, d.surname, d.email, d.specialty, d.gender, "
            + "u.account_status FROM doctors d JOIN users u ON u.id = d.user_id ";

    private final Database database;

    public DoctorDataAccessObject(Database database) {
        this.database = database;
    }

    /**
     * @return the approved doctors, sorted by surname and name (pending doctors are never shown to patients)
     * @throws StorageException if the database fails
     */
    public List<Doctor> findApproved() throws StorageException {
        String sql = SELECT_DOCTOR + "WHERE u.account_status = 'APPROVED' ORDER BY d.surname, d.name";
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet row = statement.executeQuery()) {
            List<Doctor> doctors = new ArrayList<>();
            while (row.next()) {
                doctors.add(toDoctor(row));
            }
            return doctors;
        } catch (SQLException e) {
            throw new StorageException("Cannot read the list of doctors", e);
        }
    }

    /**
     * @return the doctor with that id whatever its status, or an empty Optional
     * @throws StorageException if the database fails
     */
    public Optional<Doctor> findById(int doctorId) throws StorageException {
        String sql = SELECT_DOCTOR + "WHERE d.user_id = ?";
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, doctorId);
            try (ResultSet row = statement.executeQuery()) {
                return row.next() ? Optional.of(toDoctor(row)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new StorageException("Cannot read the doctor " + doctorId, e);
        }
    }

    /** Builds a Doctor from the current row (uses the constructor that receives the id from the database). */
    private static Doctor toDoctor(ResultSet row) throws SQLException {
        return new Doctor(
                row.getInt("user_id"),
                row.getString("name"),
                row.getString("surname"),
                row.getString("email"),
                DoctorSpecialty.valueOf(row.getString("specialty")),
                Gender.valueOf(row.getString("gender")),
                AccountStatus.valueOf(row.getString("account_status")));
    }
}
