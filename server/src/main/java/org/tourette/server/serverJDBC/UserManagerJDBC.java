package org.tourette.server.serverJDBC;

import org.tourette.common.exceptions.StorageException;
import org.tourette.common.model.User;
import org.tourette.common.model.enums.Role;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UserManagerJDBC {

    private final ConnectionManagerJDBC connection;

    public UserManagerJDBC(ConnectionManagerJDBC connection) {
        this.connection = connection;
    }

    /**
     * Register a new user in the DB. The parameters are all strings since the protocol is text-based.
     * @param username username of the user.
     * @param passwordHash password.
     * @param salt for encryption.
     * @param role the role of the new user (either DOCTOR or PATIENT).
     * @return true if the user was properly added to the DB or false otherwise.
     * @throws StorageException if there is a problem adding the user to the DB.
     */
    public boolean register(String username, String passwordHash, String salt, String role) throws StorageException {
        User existentUser = getUserByUsername(username);
        if(existentUser == null) {
            String sql = "INSERT INTO users (username, password_hash, salt, role) VALUES (?, ?, ?, ?)";

            try (Connection conn = connection.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {

                pstmt.setString(1, username);
                pstmt.setString(2, passwordHash);
                pstmt.setString(3, salt);
                pstmt.setString(4, role); // 'ADMIN', 'DOCTOR', 'PATIENT'

                int affectedRows = pstmt.executeUpdate();
                return affectedRows > 0;

            } catch (SQLException e) {
                throw new StorageException("Error registering user: " + username, e);
            }
        }
        return false;
    }


    /**
     * Method that retrieves a user receiving its username as parameter
     * @param username of the user we want to retrieve
     * @return a User object
     * @throws StorageException if there is a problem retrieving the data.
     */
    public User getUserByUsername(String username) throws StorageException {
        String sql = "SELECT * FROM users WHERE username = ?";

        try (Connection conn = connection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    int id = rs.getInt("id");
                    String dbUsername = rs.getString("username");
                    String passwordHash = rs.getString("password_hash");
                    String salt = rs.getString("salt");
                    Role role = Role.valueOf(rs.getString("role"));

                    // Return a fully constructed User object (adjust constructor to match your common module POJO)
                    return new User(id, dbUsername, passwordHash, role);
                    // TODO CHANGE THE USER INSTANTIATION
                }
            }
        } catch (SQLException e) {
            throw new StorageException("Error finding user by username: " + username, e);
        }
        return null;
    }


    /**
     * Method that retrieves the role of a user.
     * @param username username of the user whose role we want to get.
     * @return a result set that contains both the id of the user and the role of the user.
     * @throws StorageException if there is a problem retrieving the data of the user.
     */
    public Role getRole(String username) throws StorageException {
        String sql = "SELECT * FROM users WHERE username = ?";

        try (Connection conn = connection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    User user = mapResultSetToUser(rs);
                    return user.getRole();
                }
            }
        } catch (SQLException e) {
            throw new StorageException("Error finding user's role.", e);
        }
        return null;
    }

    /**
     * Replaces the password hash and salt of a user.
     * @return true if the user was found
     * @throws StorageException if the database fails
     */
    public boolean updatePassword(int userId, String passwordHash, String salt) throws StorageException {
        String sql = "UPDATE users SET password_hash = ?, salt = ? WHERE id = ?";
        try (Connection conn = connection.getConnection();
             PreparedStatement statement = conn.prepareStatement(sql)) {

            statement.setString(1, passwordHash);
            statement.setString(2, salt);
            statement.setInt(3, userId);

            return statement.executeUpdate() == 1;

        } catch (SQLException e) {
            throw new StorageException("Error updating the password of user with user ID: " + userId, e);
        }
    }

    /**
     * @return the user with that username (with the name from the patients or doctors table),
     *         or an empty Optional if it does not exist
     * @throws StorageException if the database fails
     */
    public User findByUsername(String username) throws StorageException {
        // LEFT JOIN: a user has a row in patients OR in doctors
        String sql = "SELECT u.id, u.username, u.password_hash, u.salt, u.role, "
                + "FROM users u "
                + "LEFT JOIN patients p ON p.user_id = u.id "
                + "LEFT JOIN doctors d ON d.user_id = u.id "
                + "WHERE u.username = ?";

        try (Connection conn = connection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToUser(rs);
                }
            }
        } catch (SQLException e) {
            throw new StorageException("Error fetching user with username: " + username, e);
        }
        return null;
    }

    /**
     * @return true if a user with that username exists
     * @throws StorageException if the database fails
     */
    public boolean exists(String username) throws StorageException {
        return findByUsername(username) != null;
    }

    /**
     * Helper method to map a ResultSet row to a Patient POJO.
     */
    private User mapResultSetToUser(ResultSet rs) throws SQLException {
        int id = rs.getInt("user_id");
        String username = rs.getString("username");
        String password = rs.getString("password");
        Role role = Role.valueOf(rs.getString("role"));

        return new User(id, username, password, role);
    }
}
