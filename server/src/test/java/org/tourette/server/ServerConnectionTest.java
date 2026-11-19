package org.tourette.server;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.tourette.common.exceptions.TelemedicineException;
import org.tourette.server.no.db.Database;
import org.tourette.server.no.db.UserDataAccessObject;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Socket connection test.
 * Each test starts a real server on a free port, with an empty database in a temporary
 * folder, connects real client sockets to it and checks the answers
 */
class ServerConnectionTest {

    private static final String REGISTER_ANA =
            "REGISTER_PATIENT;ana;secret123;Ana;Garcia;FEMALE;ana@example.com;600123456;2004-03-15";

    @TempDir
    Path tempFolder;

    private TelemedicineServer server;
    private UserDataAccessObject userDao; // used to approve doctors, like the administrator will

    @BeforeEach
    void startServer() throws IOException, TelemedicineException {
        Database database = new Database(tempFolder.resolve("test.db"));
        userDao = new UserDataAccessObject(database);
        server = new TelemedicineServer(0, ServerServices.create(database)); // port 0 = the OS chooses a free port
        server.start();
    }

    @AfterEach
    void stopServer() {
        server.stop();
    }

    @Test
    void clientConnectsAndLogsOut() throws IOException {
        try (TestClient client = new TestClient(server.getPort())) {
            assertEquals("OK", client.request("LOGOUT"));
        }
    }

    @Test
    void invalidLineIsAnsweredWithAnErrorAndTheConnectionStaysOpen() throws IOException {
        try (TestClient client = new TestClient(server.getPort())) {
            assertTrue(client.request("HELLO").startsWith("ERROR;INVALID_MESSAGE"));
            // The same connection still works after the error
            assertEquals("OK", client.request("LOGOUT"));
        }
    }

    @Test
    void severalClientsAreServedAtTheSameTime() throws IOException {
        try (TestClient first = new TestClient(server.getPort());
             TestClient second = new TestClient(server.getPort())) {
            // Both connected at once: each one gets its own answer
            assertTrue(second.request("LOGIN;ana;x").startsWith("ERROR"));
            assertTrue(first.request("LOGIN;luis;y").startsWith("ERROR"));
            assertEquals(2, server.getConnectedClientCount());

            assertEquals("OK", first.request("LOGOUT"));
            // The second client keeps working after the first one left
            assertEquals("OK", second.request("LOGOUT"));
        }
    }

    @Test
    void stoppingTheServerWarnsConnectedClients() throws IOException {
        try (TestClient client = new TestClient(server.getPort())) {
            client.request("LOGIN;ana;x"); // one round trip: the client is surely registered
            server.stop();
            assertEquals("SERVER_SHUTDOWN", client.readLine());
        }
    }

    @Test
    void patientRegistersThenLogsInThroughTheSocket() throws IOException {
        try (TestClient client = new TestClient(server.getPort())) {
            String registered = client.request(REGISTER_ANA);
            assertTrue(registered.startsWith("OK;"));
            String userId = registered.substring(3);

            assertEquals("OK;" + userId + ";PATIENT;Ana;Garcia", client.request("LOGIN;ana;secret123"));
            assertTrue(client.request("LOGIN;ana;wrongpass").startsWith("ERROR;AUTH_FAILED"));
            assertTrue(client.request(REGISTER_ANA).startsWith("ERROR;USER_EXISTS"));
            assertTrue(client.request("REGISTER_PATIENT;bob;123;Bob;Smith;MALE;bob@example.com;;")
                    .startsWith("ERROR;INVALID_DATA"));
        }
    }

    @Test
    void newDoctorMustWaitForApproval() throws IOException {
        try (TestClient client = new TestClient(server.getPort())) {
            assertTrue(client.request("REGISTER_DOCTOR;drlopez;secret123;Marta;Lopez;marta@example.com;NEUROLOGY;FEMALE")
                    .startsWith("OK;"));
            assertTrue(client.request("LOGIN;drlopez;secret123").startsWith("ERROR;ACCOUNT_PENDING"));
        }
    }

    @Test
    void commandsThatNeedALoginAreRejectedBeforeLoggingIn() throws IOException {
        try (TestClient client = new TestClient(server.getPort())) {
            assertTrue(client.request("SEND_SYMPTOMS;3").startsWith("ERROR;NOT_LOGGED_IN"));
        }
    }

    @Test
    void patientSeesProfileChoosesDoctorAndUpdatesData() throws IOException, TelemedicineException {
        try (TestClient client = new TestClient(server.getPort())) {
            client.request("REGISTER_DOCTOR;drlopez;secret123;Marta;Lopez;marta@example.com;NEUROLOGY;FEMALE");
            userDao.approveDoctor("drlopez");
            String anaId = client.request(REGISTER_ANA).substring(3);
            client.request("LOGIN;ana;secret123");

            assertEquals("OK;" + anaId + ";Ana;Garcia;FEMALE;ana@example.com;600123456;2004-03-15;",
                    client.request("GET_MY_PROFILE")); // last field empty: no doctor yet
            assertTrue(client.request("GET_MY_DOCTOR").startsWith("ERROR;NOT_FOUND"));

            String doctors = client.request("LIST_DOCTORS");
            assertTrue(doctors.matches("OK;\\d+;Marta;Lopez;marta@example.com;NEUROLOGY;FEMALE"), doctors);
            String martaId = doctors.split(";")[1];

            assertEquals("OK", client.request("ASSIGN_DOCTOR;" + martaId));
            assertEquals("OK;" + martaId + ";Marta;Lopez;marta@example.com;NEUROLOGY;FEMALE", client.request("GET_MY_DOCTOR"));
            assertTrue(client.request("ASSIGN_DOCTOR;999").startsWith("ERROR;NOT_FOUND"));
            assertTrue(client.request("ASSIGN_DOCTOR;abc").startsWith("ERROR;INVALID_MESSAGE"));

            assertEquals("OK", client.request("UPDATE_MY_PROFILE;Ana;Garcia;ana@example.com;;"));
            assertTrue(client.request("GET_MY_PROFILE").endsWith(";ana@example.com;;;" + martaId));
        }
    }

    @Test
    void doctorCannotUsePatientCommands() throws IOException, TelemedicineException {
        try (TestClient client = new TestClient(server.getPort())) {
            client.request("REGISTER_DOCTOR;drlopez;secret123;Marta;Lopez;marta@example.com;NEUROLOGY;FEMALE");
            userDao.approveDoctor("drlopez");
            client.request("LOGIN;drlopez;secret123");

            assertTrue(client.request("LIST_DOCTORS").startsWith("ERROR;FORBIDDEN"));
            assertTrue(client.request("ASSIGN_DOCTOR;1").startsWith("ERROR;FORBIDDEN"));
            assertTrue(client.request("GET_MY_PROFILE").endsWith(";Marta;Lopez;marta@example.com;NEUROLOGY;FEMALE"));
        }
    }

    @Test
    void passwordIsChangedOnlyWithTheCurrentPassword() throws IOException {
        try (TestClient client = new TestClient(server.getPort())) {
            client.request(REGISTER_ANA);

            assertTrue(client.request("CHANGE_PASSWORD;ana;wrongpass;newSecret456").startsWith("ERROR;AUTH_FAILED"));
            assertEquals("OK", client.request("CHANGE_PASSWORD;ana;secret123;newSecret456"));
            assertTrue(client.request("LOGIN;ana;secret123").startsWith("ERROR;AUTH_FAILED"));
            assertTrue(client.request("LOGIN;ana;newSecret456").startsWith("OK;"));
        }
    }

    /** Minimal client used only by these tests. sends a line and reads the answer line. */
    private static class TestClient implements AutoCloseable {
        private final Socket socket;
        private final BufferedReader in;
        private final PrintWriter out;

        TestClient(int port) throws IOException {
            socket = new Socket("localhost", port);
            socket.setSoTimeout(5000); // a test must fail, not hang, if no answer arrives
            in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
            out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
        }

        String request(String line) throws IOException {
            out.println(line);
            return in.readLine();
        }

        String readLine() throws IOException {
            return in.readLine();
        }

        @Override
        public void close() throws IOException {
            socket.close();
        }
    }
}