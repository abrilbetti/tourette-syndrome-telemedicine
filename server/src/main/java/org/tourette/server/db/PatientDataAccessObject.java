package org.tourette.server.db;

import org.tourette.common.exceptions.StorageException;
import org.tourette.common.model.Gender;
import org.tourette.common.model.PatientProfile;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.util.Optional;

/**
 * Data Access Object of the patients table. It reads and changes the personal data of patients
 * and the doctor they have chosen. Creating a patient stays in UserDataAccessObject,
 * because it also writes the users row in the same transaction.
 */
public class PatientDataAccessObject {

    private final Database database;

    public PatientDataAccessObject(Database database) {
        this.database = database;
    }

    /**
     * Optional becuase it can return an empty value.
     * @return the patient's profile, or an empty Optional if no patient has that id
     * @throws StorageException if the database fails
     */
    public Optional<PatientProfile> findById(int patientId) throws StorageException {
        String sql = "SELECT user_id, name, surname, gender, email, phone, date_of_birth, assigned_doctor_id "
                + "FROM patients WHERE user_id = ?";
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, patientId);
            try (ResultSet row = statement.executeQuery()) {
                if (!row.next()) {
                    return Optional.empty();
                }
                String dateOfBirth = row.getString("date_of_birth");
                int doctorId = row.getInt("assigned_doctor_id");
                if (row.wasNull()) { // getInt gives 0 for NULL; wasNull() tells the difference
                    doctorId = PatientProfile.NO_DOCTOR;
                }
                return Optional.of(new PatientProfile(
                        row.getInt("user_id"),
                        row.getString("name"),
                        row.getString("surname"),
                        Gender.valueOf(row.getString("gender")),
                        row.getString("email"),
                        row.getString("phone"),
                        dateOfBirth == null ? null : LocalDate.parse(dateOfBirth),
                        doctorId));
            }
        } catch (SQLException e) {
            throw new StorageException("Cannot read the patient " + patientId, e);
        }
    }

    /**
     * Saves the editable personal data of a patient.
     * @param phone       may be null
     * @param dateOfBirth may be null
     * @return true if the patient was found
     * @throws StorageException if the database fails
     */
    public boolean update(int patientId, String name, String surname, String email, String phone,
                          LocalDate dateOfBirth) throws StorageException {
        String sql = "UPDATE patients SET name = ?, surname = ?, email = ?, phone = ?, date_of_birth = ? "
                + "WHERE user_id = ?";
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, name);
            statement.setString(2, surname);
            statement.setString(3, email);
            statement.setString(4, phone);
            statement.setString(5, dateOfBirth == null ? null : dateOfBirth.toString());
            statement.setInt(6, patientId);
            return statement.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new StorageException("Cannot update the patient " + patientId, e);
        }
    }

    /**
     * Sets (or changes) the doctor of a patient. The foreign key makes SQLite refuse a doctor id that does not exist.
     * @param doctorId the doctor's id, or {@link PatientProfile#NO_DOCTOR} to remove the doctor
     * @return true if the patient was found
     * @throws StorageException if the database fails
     */
    public boolean setAssignedDoctor(int patientId, int doctorId) throws StorageException {
        String sql = "UPDATE patients SET assigned_doctor_id = ? WHERE user_id = ?";
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            if (doctorId == PatientProfile.NO_DOCTOR) {
                statement.setNull(1, Types.INTEGER);
            } else {
                statement.setInt(1, doctorId);
            }
            statement.setInt(2, patientId);
            return statement.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new StorageException("Cannot assign doctor " + doctorId + " to patient " + patientId, e);
        }
    }
}
