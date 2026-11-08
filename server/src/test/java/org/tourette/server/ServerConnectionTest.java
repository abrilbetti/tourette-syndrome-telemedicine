package org.tourette.server;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Socket connection test (it is required by the professor's checklist).
 * Each test starts a real server on a free port, connects real client sockets to it
 * and checks the answers.
 * Never delete tests.
 */
class ServerConnectionTest {

    private TelemedicineServer server;

    @BeforeEach
    void startServer() throws IOException {
        server = new TelemedicineServer(0); // port 0 = the OS chooses a free port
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

    /** Minimal client used only by these tests: sends a line and reads the answer line. */
    private static class TestClient implements AutoCloseable {
        private final Socket socket;
        private final BufferedReader in;
        private final PrintWriter out;

        TestClient(int port) throws IOException {
            socket = new Socket("localhost", port);
            socket.setSoTimeout(3000); // a test must fail, not hang, if no answer arrives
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