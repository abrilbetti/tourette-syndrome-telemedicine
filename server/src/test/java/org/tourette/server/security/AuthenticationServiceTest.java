package org.tourette.server.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.tourette.common.exceptions.AccountPendingException;
import org.tourette.common.exceptions.AuthenticationException;
import org.tourette.common.exceptions.InvalidInputException;
import org.tourette.common.exceptions.TelemedicineException;
import org.tourette.common.exceptions.UserAlreadyExistsException;
import org.tourette.common.model.enums.Role;
import org.tourette.server.no.db.Database;
import org.tourette.server.no.db.UserDataAccessObject;
import org.tourette.server.serverJDBC.ConnectionManagerJDBC;
import org.tourette.server.service.AuthenticationService;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests of registration and login against a real SQLite file in a temporary folder
 * (JUnit deletes the folder after each test, so the tests never touch the real database).
 *
 */
class AuthenticationServiceTest {

    @TempDir
    Path tempFolder;

    private ConnectionManagerJDBC database;
    private UserDataAccessObject userDao; // these should be replaced for lines where every manager is instantiated
    private AuthenticationService authService;

    @BeforeEach
    void createEmptyDatabase() throws TelemedicineException {
        database = new Database(tempFolder.resolve("test.db"));
        userDao = new UserDataAccessObject(database);
        authService = new AuthenticationService(userDao);
    }

    private int registerAna() throws TelemedicineException {
        return authService.registerPatient("ana", "secret123", "Ana", "Garcia", "FEMALE",
                "ana@example.com", "600 123 456", "2004-03-15");
    }

    @Test
    void registeredPatientCanLogIn() throws TelemedicineException {
        int id = registerAna();

        User account = authService.login("ana", "secret123");

        assertTrue(id > 0);
        assertEquals(id, account.id());
        assertEquals(Role.PATIENT, account.role());
        assertEquals("Ana", account.name());
        assertEquals("Garcia", account.surname());
    }

    @Test
    void phoneAndDateOfBirthAreOptional() throws TelemedicineException {
        authService.registerPatient("luis", "secret123", "Luis", "Perez", "MALE", "luis@example.com", "", "");

        assertEquals(Role.PATIENT, authService.login("luis", "secret123").role());
    }

    @Test
    void doctorCannotLogInUntilApproved() throws TelemedicineException {
        authService.registerDoctor("drlopez", "secret123", "Marta", "Lopez", "marta@example.com", "NEUROLOGY", "FEMALE");

        assertThrows(AccountPendingException.class, () -> authService.login("drlopez", "secret123"));

        assertTrue(userDao.approveDoctor("drlopez"));
        assertEquals(Role.DOCTOR, authService.login("drlopez", "secret123").role());
    }

    @Test
    void wrongPasswordAndUnknownUserAreRejected() throws TelemedicineException {
        registerAna();

        assertThrows(AuthenticationException.class, () -> authService.login("ana", "wrongpass"));
        assertThrows(AuthenticationException.class, () -> authService.login("nobody", "secret123"));
    }

    @Test
    void usernameCannotBeRegisteredTwiceEvenWithAnotherRole() throws TelemedicineException {
        registerAna();

        assertThrows(UserAlreadyExistsException.class,
                () -> authService.registerDoctor("ana", "other1234", "Ana", "Lopez", "ana.lopez@example.com", "NEUROLOGY", "FEMALE"));
    }

    @Test
    void invalidFieldsAreRejectedWithTheFieldName() {
        assertEquals("password", fieldOf(() -> authService.registerPatient("ana", "123", "Ana", "Garcia",
                "FEMALE", "ana@example.com", "", "")));
        assertEquals("email", fieldOf(() -> authService.registerPatient("ana", "secret123", "Ana", "Garcia",
                "FEMALE", "not-an-email", "", "")));
        assertEquals("gender", fieldOf(() -> authService.registerPatient("ana", "secret123", "Ana", "Garcia",
                "OTHER", "ana@example.com", "", "")));
        assertEquals("dateOfBirth", fieldOf(() -> authService.registerPatient("ana", "secret123", "Ana", "Garcia",
                "FEMALE", "ana@example.com", "", "15/03/2004")));
        assertEquals("phone", fieldOf(() -> authService.registerPatient("ana", "secret123", "Ana", "Garcia",
                "FEMALE", "ana@example.com", "abc", "")));
        assertEquals("specialty", fieldOf(() -> authService.registerDoctor("drx", "secret123", "X", "Y",
                "x@example.com", "SURGERY", "MALE")));
        assertEquals("email", fieldOf(() -> authService.registerDoctor("drx", "secret123", "X", "Y",
                "no-email", "NEUROLOGY", "MALE")));
    }

    @Test
    void thePasswordIsNeverStoredInPlainText() throws Exception {
        registerAna();

        // look directly inside the database table
        try (Connection connection = database.getConnection();
             Statement statement = connection.createStatement();
             ResultSet row = statement.executeQuery("SELECT password_hash, salt FROM users WHERE username = 'ana'")) {
            assertTrue(row.next());
            assertNotEquals("secret123", row.getString("password_hash"));
            assertTrue(row.getString("salt").length() > 0);
        }
    }

    @Test
    void passwordCanBeChangedOnlyWithTheCurrentOne() throws TelemedicineException {
        registerAna();

        // wrong current password: nothing changes
        assertThrows(AuthenticationException.class, () -> authService.changePassword("ana", "wrongpass", "newSecret456"));
        // new password too short
        assertEquals("newPassword", fieldOf(() -> authService.changePassword("ana", "secret123", "short")));

        authService.changePassword("ana", "secret123", "newSecret456");

        assertThrows(AuthenticationException.class, () -> authService.login("ana", "secret123"));
        assertEquals(Role.PATIENT, authService.login("ana", "newSecret456").role());
    }

    @Test
    void unknownUserCannotChangeAPassword() {
        assertThrows(AuthenticationException.class, () -> authService.changePassword("nobody", "secret123", "newSecret456"));
    }

    /** Runs a registration that must fail and returns the name of the field it complained about. */
    private static String fieldOf(org.junit.jupiter.api.function.Executable registration) {
        return assertThrows(InvalidInputException.class, registration).getFieldName();
    }
}