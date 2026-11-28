package patient.infrastructure.network;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import javax.net.ssl.KeyManagerFactory;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLHandshakeException;
import javax.net.ssl.SSLServerSocket;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;
import java.security.KeyStore;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests that PatientServerConnection, created with its normal public constructor (the one the application uses),
 * always talks to the server with TLS 1.3.
 * The message framing (one JSON per line, guard clauses...) is tested in PatientServerConnectionTest with plain TCP.
 * Every test uses port 0 (any free port), so it never collides with port 9000 of PatientServerConnectionTest.
 */
class PatientServerConnectionTlsTest {

    private static final String PASSWORD = "TicTrackTLS2026";
    private static final int TIMEOUT_MS = 7000;

    private ServerSocket testServer;

    @AfterEach
    void closeServer() throws IOException {
        if (testServer != null) {
            testServer.close();
        }
    }

    @Test
    void sendsAndReceivesJsonThroughTls() throws Exception {
        testServer = tlsTestServer("/tls/server-keystore.p12");
        Thread server = startEchoServer(testServer);

        String request = "{\"type\":\"REQUEST\",\"action\":\"LOGIN\",\"data\":{\"username\":\"lucía\",\"password\":\"Tics2026!\"}}";

        try (PatientServerConnection connection = new PatientServerConnection("localhost", testServer.getLocalPort())) {
            connection.connect(); // TLS handshake with the real TicTrack certificate
            assertTrue(connection.isConnected());

            connection.sendTextMessage(request);
            assertEquals(request, connection.receiveTextMessage(), "The JSON must arrive unchanged through TLS");
        }
        server.join(TIMEOUT_MS);
    }

    @Test
    void refusesFakeServer() throws Exception {
        // A server with a different key pair, like a man-in-the-middle attack
        testServer = tlsTestServer("/tls/untrusted-keystore.p12");
        Thread server = startEchoServer(testServer);

        try (PatientServerConnection connection = new PatientServerConnection("localhost", testServer.getLocalPort())) {
            assertThrows(SSLHandshakeException.class, connection::connect);
            assertFalse(connection.isConnected(), "After a failed handshake the patient must not be connected");
        }
        server.join(TIMEOUT_MS);
    }

    @Test
    void doesNotTalkPlainTcp() throws Exception {
        // A server without TLS (like the server before encryption): the application must not send data in clear text
        testServer = new ServerSocket(0);
        Thread server = new Thread(() -> {
            try (Socket ignored = testServer.accept()) {
                Thread.sleep(TIMEOUT_MS);
            } catch (Exception e) {
                // the test closes the server socket at the end
            }
        });
        server.start();

        try (PatientServerConnection connection = new PatientServerConnection("localhost", testServer.getLocalPort())) {
            assertThrows(SocketTimeoutException.class, connection::connect);
            assertFalse(connection.isConnected());
        }
    }

    // Helpers

    /**
     * Builds a TLS 1.3 test server on a free port with a key file of the test resources.
     * @param keystoreResource path of the key file inside src/test/resources
     * @return a bound SSLServerSocket
     */
    private SSLServerSocket tlsTestServer(String keystoreResource) throws Exception {
        KeyStore keyStore = KeyStore.getInstance("PKCS12");
        try (InputStream in = getClass().getResourceAsStream(keystoreResource)) {
            assertNotNull(in, "Missing test resource " + keystoreResource);
            keyStore.load(in, PASSWORD.toCharArray());
        }
        KeyManagerFactory keyManagerFactory = KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm());
        keyManagerFactory.init(keyStore, PASSWORD.toCharArray());
        SSLContext context = SSLContext.getInstance("TLSv1.3");
        context.init(keyManagerFactory.getKeyManagers(), null, null);

        SSLServerSocket socket = (SSLServerSocket) context.getServerSocketFactory().createServerSocket(0);
        socket.setEnabledProtocols(new String[]{"TLSv1.3"});
        return socket;
    }

    /**
     * Starts a thread that accepts ONE client, reads one line and sends the same line back.
     * @param socket server socket to accept on
     * @return the started thread
     */
    private Thread startEchoServer(ServerSocket socket) {
        Thread thread = new Thread(() -> {
            try (Socket client = socket.accept()) {
                client.setSoTimeout(TIMEOUT_MS);
                BufferedReader reader = new BufferedReader(new InputStreamReader(client.getInputStream(), StandardCharsets.UTF_8));
                BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(client.getOutputStream(), StandardCharsets.UTF_8));
                String line = reader.readLine();
                if (line != null) {
                    writer.write(line);
                    writer.write('\n');
                    writer.flush();
                }
            } catch (IOException e) {
                // expected when the client refuses the server
            }
        });
        thread.start();
        return thread;
    }
}