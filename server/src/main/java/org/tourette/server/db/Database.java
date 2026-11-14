package org.tourette.server.db;

import org.tourette.common.exceptions.StorageException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * The server's database
 * <p>
 * SQLite needs no database server: the sqlite-jdbc library reads and writes the file directly.
 * The tables are created automatically the first time the server starts.
 * <p>
 * Tables: {@code users} has what every account shares (login data, role, status);
 * {@code patients} and {@code doctors} add the personal data of each role. Both point to
 * {@code users.id} with a foreign key (one-to-one relationship).
 * <p>
 * Each operation opens its own short-lived {@link Connection} (try-with-resources), so the
 * threads of different clients never share a connection.
 */
public class Database {

    private static final String CREATE_USERS = """
            CREATE TABLE IF NOT EXISTS users (
                id             INTEGER PRIMARY KEY AUTOINCREMENT,
                username       TEXT    NOT NULL UNIQUE,
                password_hash  TEXT    NOT NULL,
                salt           TEXT    NOT NULL,
                role           TEXT    NOT NULL CHECK (role IN ('ADMIN', 'DOCTOR', 'PATIENT')),
                account_status TEXT    NOT NULL CHECK (account_status IN ('PENDING_APPROVAL', 'APPROVED')),
                created_at     TEXT    NOT NULL
            )
            """;

    private static final String CREATE_PATIENTS = """
            CREATE TABLE IF NOT EXISTS patients (
                user_id       INTEGER PRIMARY KEY REFERENCES users(id) ON DELETE CASCADE,
                name          TEXT    NOT NULL,
                surname       TEXT    NOT NULL,
                gender        TEXT    NOT NULL,
                email         TEXT    NOT NULL,
                phone         TEXT,
                date_of_birth TEXT,
                -- NULL until the patient chooses a doctor ("Find a doctor" screen)
                assigned_doctor_id INTEGER REFERENCES doctors(user_id)
            )
            """;

    private static final String CREATE_DOCTORS = """
            CREATE TABLE IF NOT EXISTS doctors (
                user_id   INTEGER PRIMARY KEY REFERENCES users(id) ON DELETE CASCADE,
                name      TEXT    NOT NULL,
                surname   TEXT    NOT NULL,
                email     TEXT    NOT NULL,
                specialty TEXT    NOT NULL,
                gender    TEXT    NOT NULL
            )
            """;

    private final String url;

    /**
     * Opens (or creates) the database file and makes sure all the tables exist.
     *
     * @param file path of the .db file; its folder is created if needed
     * @throws StorageException if the folder or the tables cannot be created
     */
    public Database(Path file) throws StorageException {
        try {
            Path folder = file.toAbsolutePath().getParent();
            if (folder != null) {
                Files.createDirectories(folder);
            }
        } catch (IOException e) {
            throw new StorageException("Cannot create the folder of the database " + file, e);
        }
        this.url = "jdbc:sqlite:" + file.toAbsolutePath();
        createTables();
    }

    /**
     * @return a new connection; the caller must close it (use try-with-resources)
     * @throws SQLException if the database file cannot be opened
     */
    public Connection getConnection() throws SQLException {
        Connection connection = DriverManager.getConnection(url);
        try (Statement statement = connection.createStatement()) {
            statement.execute("PRAGMA foreign_keys = ON");  // SQLite checks foreign keys only if asked
            statement.execute("PRAGMA busy_timeout = 5000"); // wait up to 5sec  if another thread is writing
        }
        return connection;
    }

    private void createTables() throws StorageException {
        try (Connection connection = getConnection();
             Statement statement = connection.createStatement()) {
            statement.execute(CREATE_USERS);
            statement.execute(CREATE_DOCTORS);  // before patients, because patients point to doctors
            statement.execute(CREATE_PATIENTS);
        } catch (SQLException e) {
            throw new StorageException("Cannot create the database tables", e);
        }
    }
}
