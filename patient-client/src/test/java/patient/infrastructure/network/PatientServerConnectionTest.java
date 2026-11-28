package patient.infrastructure.network;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for validating the transport layer using TCP protocol.
 * NOTE: the tests that connect use plain TCP (Socket::new) on purpose: they test the message framing, not the
 * encryption. TLS is tested in PatientServerConnectionTlsTest and in security/TlsClientSocketFactoryTest.
 */
public class PatientServerConnectionTest {
    // -------------> GUARD CLAUSES TESTS
    @Test
    public void shouldInitiallyBeDisconnected(){
        PatientServerConnection connection = new PatientServerConnection("localhost", 9000);
        assertFalse(connection.isConnected(), "Connection should initially be disconnected");
    }

    @Test
    public void sendTextMessageShouldFailWithoutConnection(){
        PatientServerConnection connection = new PatientServerConnection("localhost", 9000);
        assertThrows(IllegalStateException.class, new Executable() {
            @Override
            public void execute() throws Throwable {
                connection.sendTextMessage("{\"action\":\"LOGIN\"}");
            }
        });
    }

    @Test
    public void receiveTextMessageShouldFailWithoutConnection(){
        PatientServerConnection connection = new PatientServerConnection("localhost", 9000);
        assertThrows(IllegalStateException.class, new Executable() {
            @Override
            public void execute() throws Throwable {
                connection.receiveTextMessage();
            }
        });
    }

    @Test
    public void closeShouldBeSafeWithoutConnection(){
        PatientServerConnection connection = new PatientServerConnection("localhost", 9000);
        assertDoesNotThrow(new Executable() {
            @Override
            public void execute() throws Throwable {
                connection.close();
            }
        });

        assertFalse(connection.isConnected());
    }

    // -------------> TEST CONNECTION

    /**
     * Tests a successful TCP connection
     */
    @Test
    public void shouldConnectSuccessfully(){
        // Create a temporary TCP server on an available port
        try(ServerSocket serverSocket = new ServerSocket(9000);
            PatientServerConnection connection = new PatientServerConnection("localhost", 9000, Socket::new)){ // throws IOException

            // Connect the patient to the server
            connection.connect(); // initializes the patient-side socket

            // Verify that the client is connected
            assertTrue(connection.isConnected(), "The patient should be connected to the server");

            // Accept the incoming connection on the server's side
            try(Socket serverSideSocket = serverSocket.accept()){ // accept() retrieves the server-side socket to enable
                //connection between both sides (patient and server)
                assertTrue(serverSideSocket.isConnected());
                // NOTE: serverSideSocket resource must be declared in its own catch block because accept() is a BLOCKING
                //METHOD,
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Tests duplicate connections.
     */
    @Test
    public void connectShouldRejectDuplicateConnections(){
        try(ServerSocket serverSocket = new ServerSocket(9000); // throws IOException
            PatientServerConnection connection = new PatientServerConnection("localhost", 9000, Socket::new)) { // throws IOException

            connection.connect();

            assertThrows(IllegalStateException.class, new Executable() {
                @Override
                public void execute() throws Throwable {
                    connection.connect();
                }
            });

            // Verify that the original connection is still available
            assertTrue(connection.isConnected());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // -------------> TEST SENDING MESSAGES

    /**
     * Tests sending a well-formed message.
     * Checking whether the JSON contains valid login information is ot of the scope of this test. That is the responsibility
     * of our protocol tests.
     */
    @Test
    public void shouldSendTextMessageSuccessfully(){
        try(ServerSocket serverSocket = new ServerSocket(9000); // throws IOException
            PatientServerConnection connection = new PatientServerConnection("localhost", 9000, Socket::new)) { // throws IOException

            // Connect the patient to the server
            connection.connect();

            // Accept the connection on the server's side
            try(Socket serverSideSocket = serverSocket.accept()){
                BufferedReader serverReader = new BufferedReader(new InputStreamReader(serverSideSocket.getInputStream(),
                        StandardCharsets.UTF_8));

                String expectedRequestToServer = "{\"type\":\"REQUEST\",\"action\":\"LOGIN\"}";

                // Patient sends the message
                connection.sendTextMessage(expectedRequestToServer);

                // Server receives the message
                String actualRequestToServer = serverReader.readLine();

                // Check if the content of expected message and actual message match
                assertEquals(expectedRequestToServer, actualRequestToServer, "The server should have received the same JSON text message");
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Tests invalid message formats (borderline cases)
     */
    @Test
    public void sendTextMessageShouldRejectInvalidMessageFormats(){
        try(ServerSocket serverSocket = new ServerSocket(9000); // throws IOException
            PatientServerConnection connection = new PatientServerConnection("localhost", 9000, Socket::new)){

            // Connect the patient to the server
            connection.connect();

            // Borderline cases -> invalid text messages
            String nullMessage = null;
            String emptyMessage = "";
            String whitespaceOnlyMessage = "    ";
            String newlineMessage = "Abril\nLucia";
            String carriageReturnMessage = "Abril\rLucia";

            assertThrows(IllegalArgumentException.class, new Executable() {
                @Override
                public void execute() throws Throwable {
                    connection.sendTextMessage(nullMessage);
                }
            });
            assertThrows(IllegalArgumentException.class, new Executable() {
                @Override
                public void execute() throws Throwable {
                    connection.sendTextMessage(emptyMessage);
                }
            });
            assertThrows(IllegalArgumentException.class, new Executable() {
                @Override
                public void execute() throws Throwable {
                    connection.sendTextMessage(whitespaceOnlyMessage);
                }
            });
            assertThrows(IllegalArgumentException.class, new Executable() {
                @Override
                public void execute() throws Throwable {
                    connection.sendTextMessage(newlineMessage);
                }
            });
            assertThrows(IllegalArgumentException.class, new Executable() {
                @Override
                public void execute() throws Throwable {
                    connection.sendTextMessage(carriageReturnMessage);
                }
            });

            // Verify that invalid messages did not close the connection
            assertTrue(connection.isConnected());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // -------------> TEST RECEIVING MESSAGES

    /**
     * Tests the communication in the opposite direction: hospital server -> patient client
     */
    @Test
    public void shouldReceiveTextMessageSuccessfully(){
        try(ServerSocket serverSocket = new ServerSocket(9000); // throws IOException
            PatientServerConnection connection = new PatientServerConnection("localhost", 9000, Socket::new)) {

            // Connect the patient to the server
            connection.connect();

            // Accept the connection on the server's side
            try(Socket serverSideSocket = serverSocket.accept()){
                BufferedWriter serverWriter = new BufferedWriter(new OutputStreamWriter(serverSideSocket.getOutputStream(),
                        StandardCharsets.UTF_8));

                String expectedResponseFromServer =  "{\"type\":\"RESPONSE\",\"status\":\"OK\"}";

                // Server sends the message to the patient
                serverWriter.write(expectedResponseFromServer);
                serverWriter.newLine();
                serverWriter.flush();

                // Patient receives the message
                String actualResponseFromServer = connection.receiveTextMessage();

                // Check if the content of expected message and actual message match
                assertEquals(expectedResponseFromServer, actualResponseFromServer, "The patient should have received the same JSON text message");
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Tests unexpected server disconnection.
     * This tests verifies that our application can detect when the server closes the TCP stream without sending a response.
     * NOTE: isConnected() may still return true after the remote server disconnects, since this method indicates that the
     * socket was successfully connected at some point. It does not continuously verify that the remote endpoint remains
     * reachable. Therefore, our EOFException is a key mechanism for detecting remote disconnections.
     */
    @Test
    public void receiveTextMessageShouldDetectServerDisconnection(){
        try(ServerSocket serverSocket = new ServerSocket(9000); // throws IOException
            PatientServerConnection connection = new PatientServerConnection("localhost", 9000, Socket::new)) {

            // Connect the patient to the server
            connection.connect();

            // Accept and immediately close the server-side connection
            try(Socket serverSideSocket = serverSocket.accept()){
                // No message is sent
            }

            // Patient attempts to receive a message
            assertThrows(EOFException.class, new Executable() {
                @Override
                public void execute() throws Throwable {
                    connection.receiveTextMessage();
                }
            });
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // -------------> TEST CLOSING AND RECONNECTING
    @Test
    public void shouldReconnectAfterClosing(){
        try(ServerSocket serverSocket = new ServerSocket(9000); // throws IOException
            PatientServerConnection connection = new PatientServerConnection("localhost", 9000, Socket::new)) {

            // Connect the patient to the server for the first time
            connection.connect(); // creates the first patient-side socket (see implementation)
            assertTrue(connection.isConnected());

            try(Socket serverSideSocket1 = serverSocket.accept()){
                connection.close(); // closes the first patient-side socket
                assertFalse(connection.isConnected());
                assertTrue(serverSideSocket1.isConnected());
            }

            // Connect the patient to the server for the second time using the same object
            connection.connect(); // creates the second patient-side socket
            assertTrue(connection.isConnected());

            try(Socket serverSideSocket2 = serverSocket.accept()){
                assertTrue(serverSideSocket2.isConnected());
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

}
