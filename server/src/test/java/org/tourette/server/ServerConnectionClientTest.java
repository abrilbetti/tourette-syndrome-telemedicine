package org.tourette.server;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.tourette.common.exceptions.RequestRejectedException;
import org.tourette.common.exceptions.ServerConnectionException;
import org.tourette.common.exceptions.TelemedicineException;
import org.tourette.common.model.Doctor;
import org.tourette.common.model.PatientProfile;
import org.tourette.common.model.enums.Role;
import org.tourette.common.network.LoginResult;
import org.tourette.common.network.ServerConnection;
import org.tourette.common.protocol.ErrorCode;
import org.tourette.server.no.db.Database;
import org.tourette.server.no.db.UserDataAccessObject;
import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * End to end test: the REAL client class used by the apps ({@link ServerConnection}, in common)
 * talks to a REAL server with an empty database
 */
class ServerConnectionClientTest {

    @TempDir
    Path tempFolder;

    private TelemedicineServer server;
    private UserDataAccessObject userDao;

    @BeforeEach
    void startServer() throws IOException, TelemedicineException {
        Database database = new Database(tempFolder.resolve("test.db"));
        userDao = new UserDataAccessObject(database);
        server = new TelemedicineServer(0, ServerServices.create(database));
        server.start();
    }

    @AfterEach
    void stopServer() {
        server.stop();
    }

    private ServerConnection connect() throws ServerConnectionException {
        return new ServerConnection("localhost", server.getPort());
    }

    @Test
    void wholePatientJourney() throws TelemedicineException {
        try (ServerConnection connection = connect()) {
            int martaId = connection.registerDoctor("drlopez", "secret123", "Marta", "Lopez",
                    "marta@example.com", "NEUROLOGY", "FEMALE");
            userDao.approveDoctor("drlopez");
            int anaId = connection.registerPatient("ana", "secret123", "Ana", "Garcia", "FEMALE",
                    "ana@example.com", "", "2004-03-15");

            LoginResult login = connection.login("ana", "secret123");
            assertEquals(anaId, login.userId());
            assertEquals(Role.PATIENT, login.role());

            PatientProfile profile = connection.getMyPatientProfile();
            assertEquals("Ana", profile.name());
            assertFalse(profile.hasDoctor());
            assertTrue(connection.getMyDoctor().isEmpty());

            List<Doctor> doctors = connection.listDoctors();
            assertEquals(1, doctors.size());
            connection.assignDoctor(doctors.get(0).getDoctorID());
            assertEquals(martaId, connection.getMyDoctor().orElseThrow().getDoctorID());

            connection.updateMyProfile("Ana", "Garcia Ruiz", "ana@example.com", "+34 600 123 456",
                    LocalDate.of(2004, 3, 15));
            assertEquals("Garcia Ruiz", connection.getMyPatientProfile().surname());

            connection.logout();
            assertTrue(connection.isClosed());
        }
    }

    @Test
    void serverErrorsArriveAsRequestRejectedWithTheirCode() throws TelemedicineException {
        try (ServerConnection connection = connect()) {
            connection.registerDoctor("drlopez", "secret123", "Marta", "Lopez", "marta@example.com", "NEUROLOGY", "FEMALE");

            RequestRejectedException wrong = assertThrows(RequestRejectedException.class,
                    () -> connection.login("drlopez", "wrongpass"));
            assertEquals(ErrorCode.AUTH_FAILED, wrong.getErrorCode());
            assertEquals("Wrong username or password", wrong.getMessage());

            RequestRejectedException pending = assertThrows(RequestRejectedException.class,
                    () -> connection.login("drlopez", "secret123"));
            assertEquals(ErrorCode.ACCOUNT_PENDING, pending.getErrorCode());

            RequestRejectedException invalid = assertThrows(RequestRejectedException.class,
                    () -> connection.registerPatient("bob", "secret123", "Bob", "Smith", "MALE", "bob-at-mail", "", ""));
            assertEquals(ErrorCode.INVALID_DATA, invalid.getErrorCode());
            assertTrue(invalid.getMessage().startsWith("email"));

            // after errors the same connection keeps working
            assertFalse(connection.isClosed());
        }
    }

    @Test
    void changedPasswordIsTheOnlyOneThatWorks() throws TelemedicineException {
        try (ServerConnection connection = connect()) {
            connection.registerPatient("ana", "secret123", "Ana", "Garcia", "FEMALE", "ana@example.com", "", "");
            connection.changePassword("ana", "secret123", "newSecret456");

            assertThrows(RequestRejectedException.class, () -> connection.login("ana", "secret123"));
            assertEquals(Role.PATIENT, connection.login("ana", "newSecret456").role());
        }
    }

    @Test
    void stoppedServerGivesAConnectionErrorNotARejection() throws TelemedicineException {
        ServerConnection connection = connect();
        connection.registerPatient("ana", "secret123", "Ana", "Garcia", "FEMALE", "ana@example.com", "", "");

        server.stop();

        assertThrows(ServerConnectionException.class, () -> connection.login("ana", "secret123"));
        assertTrue(connection.isClosed());
    }

    @Test
    void unreachableServerIsReportedClearly() {
        server.stop();

        ServerConnectionException e = assertThrows(ServerConnectionException.class, this::connect);
        assertTrue(e.getMessage().startsWith("Cannot connect to the server"));
    }
}
