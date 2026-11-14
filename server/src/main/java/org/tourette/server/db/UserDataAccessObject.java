package org.tourette.server.db;

import org.tourette.common.exceptions.StorageException;
import org.tourette.common.exceptions.UserAlreadyExistsException;
import org.tourette.common.model.AccountStatus;
import org.tourette.common.model.DoctorSpecialty;
import org.tourette.common.model.Gender;
import org.tourette.common.model.Role;
import org.tourette.server.model.UserAccount;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Data Access Object of the users, patients and doctors tables:
 * the ONLY class that writes SQL for accounts. It does not validate or hash anything;
 * that is the job of {@code AuthenticationService}.
 * <p>
 * Every query uses a {@link PreparedStatement} with {@code ?} parameters. The values are sent
 * separately from the SQL text.
 */
public class UserDataAccessObject {

    /** SQLite error code for a violated constraint (it can hapens with UNIQUE username) */
    private static final int SQLITE_CONSTRAINT = 19;

    private final Database database;

    public UserDataAccessObject(Database database) {
        this.database = database;
    }

    /** A user row together with its password data. Only used inside the server to check a login */
    public record StoredUser(UserAccount account, String passwordHash, String salt) {
    }

    /**
     * Inserts a patient: one row in users and one in patients, in a single transaction
     * (either both rows are saved or none)
     *
     * @param dateOfBirth may be null
     * @param phone       may be null
     * @return the id generated for the new user
     * @throws UserAlreadyExistsException if the username is taken
     * @throws StorageException           if the database fails
     */
    public int insertPatient(String username, String passwordHash, String salt, String name, String surname,
                             Gender gender, String email, String phone, LocalDate dateOfBirth)
            throws UserAlreadyExistsException, StorageException {
        String sql = "INSERT INTO patients (user_id, name, surname, gender, email, phone, date_of_birth) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection connection = database.getConnection()) {
            connection.setAutoCommit(false); // start a transaction
            try {
                int userId = insertUser(connection, username, passwordHash, salt, Role.PATIENT, AccountStatus.APPROVED);
                try (PreparedStatement statement = connection.prepareStatement(sql)) {
                    statement.setInt(1, userId);
                    statement.setString(2, name);
                    statement.setString(3, surname);
                    statement.setString(4, gender.name());
                    statement.setString(5, email);
                    statement.setString(6, phone);
                    statement.setString(7, dateOfBirth == null ? null : dateOfBirth.toString());
                    statement.executeUpdate();
                }
                connection.commit(); // both rows are saved together
                return userId;
            } catch (SQLException e) {
                connection.rollback(); // undo the users row if the patients row failed
                throw e;
            }
        } catch (SQLException e) {
            throw translate(e, username, "Cannot save the new patient");
        }
    }

    /**
     * Inserts a doctor (users + doctors rows, one transaction). Doctors start PENDING_APPROVAL.
     *
     * @return the id generated for the new user
     * @throws UserAlreadyExistsException if the username is taken
     * @throws StorageException           if the database fails
     */
    public int insertDoctor(String username, String passwordHash, String salt, String name, String surname,
                            String email, DoctorSpecialty specialty, Gender gender)
            throws UserAlreadyExistsException, StorageException {
        String sql = "INSERT INTO doctors (user_id, name, surname, email, specialty, gender) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection connection = database.getConnection()) {
            connection.setAutoCommit(false);
            try {
                int userId = insertUser(connection, username, passwordHash, salt, Role.DOCTOR,
                        AccountStatus.PENDING_APPROVAL);
                try (PreparedStatement statement = connection.prepareStatement(sql)) {
                    statement.setInt(1, userId);
                    statement.setString(2, name);
                    statement.setString(3, surname);
                    statement.setString(4, email);
                    statement.setString(5, specialty.name());
                    statement.setString(6, gender.name());
                    statement.executeUpdate();
                }
                connection.commit();
                return userId;
            } catch (SQLException e) {
                connection.rollback(); // undo the users row if the doctors row failed
                throw e;
            }
        } catch (SQLException e) {
            throw translate(e, username, "Cannot save the new doctor");
        }
    }

    /**
     * @return the user with that username (with the name from the patients or doctors table),
     *         or an empty Optional if it does not exist
     * @throws StorageException if the database fails
     */
    public Optional<StoredUser> findByUsername(String username) throws StorageException {
        // LEFT JOIN: a user has a row in patients OR in doctors; COALESCE takes the one that exists
        String sql = "SELECT u.id, u.username, u.password_hash, u.salt, u.role, u.account_status, "
                + "COALESCE(p.name, d.name, '') AS name, COALESCE(p.surname, d.surname, '') AS surname "
                + "FROM users u "
                + "LEFT JOIN patients p ON p.user_id = u.id "
                + "LEFT JOIN doctors d ON d.user_id = u.id "
                + "WHERE u.username = ?";
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            try (ResultSet row = statement.executeQuery()) {
                if (!row.next()) {
                    return Optional.empty();
                }
                UserAccount account = new UserAccount(
                        row.getInt("id"),
                        row.getString("username"),
                        Role.valueOf(row.getString("role")),
                        AccountStatus.valueOf(row.getString("account_status")),
                        row.getString("name"),
                        row.getString("surname"));
                return Optional.of(new StoredUser(account, row.getString("password_hash"), row.getString("salt")));
            }
        } catch (SQLException e) {
            throw new StorageException("Cannot read the user " + username, e);
        }
    }

    /**
     * @return true if a user with that username exists
     * @throws StorageException if the database fails
     */
    public boolean exists(String username) throws StorageException {
        return findByUsername(username).isPresent();
    }

    /**
     * Marks a doctor account as APPROVED (used by the administrator)
     *
     * @return true if a pending doctor with that username was found and approved
     * @throws StorageException if the database fails
     */
    public boolean approveDoctor(String username) throws StorageException {
        String sql = "UPDATE users SET account_status = 'APPROVED' "
                + "WHERE username = ? AND role = 'DOCTOR' AND account_status = 'PENDING_APPROVAL'";
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            return statement.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new StorageException("Cannot approve the doctor " + username, e);
        }
    }

    /**
     * Replaces the password hash and salt of a user.
     * @return true if the user was found
     * @throws StorageException if the database fails
     */
    public boolean updatePassword(int userId, String passwordHash, String salt) throws StorageException {
        String sql = "UPDATE users SET password_hash = ?, salt = ? WHERE id = ?";
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, passwordHash);
            statement.setString(2, salt);
            statement.setInt(3, userId);
            return statement.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new StorageException("Cannot change the password of user " + userId, e);
        }
    }
    /** Inserts the shared part of an account and returns the generated id. */
    private int insertUser(Connection connection, String username, String passwordHash, String salt,
                           Role role, AccountStatus status) throws SQLException {
        String sql = "INSERT INTO users (username, password_hash, salt, role, account_status, created_at) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, username);
            statement.setString(2, passwordHash);
            statement.setString(3, salt);
            statement.setString(4, role.name());
            statement.setString(5, status.name());
            statement.setString(6, LocalDateTime.now().toString());
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new SQLException("The database did not return the id of the new user");
                }
                return keys.getInt(1);
            }
        }
    }

    /** Converts a SQL error into our own exception: a UNIQUE violation means the username is taken. */
    private static StorageException translate(SQLException e, String username, String message)
            throws UserAlreadyExistsException {
        if (e.getErrorCode() == SQLITE_CONSTRAINT) {
            // Two clients registering the same username at the same moment: the UNIQUE constraint
            throw new UserAlreadyExistsException(username);
        }
        return new StorageException(message, e);
    }
}