package patient.infrastructure.security;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import javax.net.ssl.KeyManagerFactory;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLHandshakeException;
import javax.net.ssl.SSLServerSocket;
import javax.net.ssl.SSLSocket;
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
 * Tests for TlsClientSocketFactory: the client side of the encrypted connection.
 * The test servers are built here with the standard Java classes and the test copies of the key files:
 *  - server-keystore.p12: the real TicTrack server key, so the client must accept it
 *  - untrusted-keystore.p12: a different key, like a fake server, so the client must refuse it
 * Every test uses port 0 (any free port), so it never collides with port 9000.
 */
class TlsClientSocketFactoryTest {

    private static final String PASSWORD = "TicTrackTLS2026";
    private static final int TIMEOUT_MS = 2000;

    private ServerSocket testServer;

    @AfterEach
    void closeServer() throws IOException {
        if (testServer != null) {
            testServer.close();
        }
    }

    @Test
    void connectsToRealServerWithTls13AndKeepsJsonUnchanged() throws Exception {
        testServer = tlsTestServer("/tls/server-keystore.p12");
        Thread server = startEchoServer(testServer);

        String request = "{\"type\":\"REQUEST\",\"action\":\"GET_DOCTORS\",\"data\":{\"name\":\"Fandiño\"}}";

        // Uses the real trust file of the application (src/main/resources/tls/client-truststore.p12)
        try (SSLSocket socket = TlsClientSocketFactory.connect("localhost", testServer.getLocalPort())) {
            BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8));
            BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
            writer.write(request);
            writer.write('\n');
            writer.flush();

            assertEquals(request, reader.readLine(), "The JSON line must arrive unchanged through TLS");
            assertEquals("TLSv1.3", socket.getSession().getProtocol());
            assertEquals(TlsClientSocketFactory.ANSWER_TIMEOUT_MS, socket.getSoTimeout(),
                    "After the handshake the socket waits at most 60 s for each answer of the server");        }
        server.join(TIMEOUT_MS);
    }

    @Test
    void refusesServerWithUnknownCertificate() throws Exception {
        // A "fake server" with a different key pair, like a man-in-the-middle attack
        testServer = tlsTestServer("/tls/untrusted-keystore.p12");
        Thread server = startEchoServer(testServer);

        SSLHandshakeException e = assertThrows(SSLHandshakeException.class,
                () -> TlsClientSocketFactory.connect("localhost", testServer.getLocalPort()));
        assertTrue(e.getMessage().contains("could not be verified"));
        server.join(TIMEOUT_MS);
    }

    @Test
    void serverWithoutTlsGivesTimeoutInsteadOfWaitingForever() throws Exception {
        // A plain TCP server (like the server before TLS) accepts the connection but never answers the handshake
        testServer = new ServerSocket(0);
        Thread server = new Thread(() -> {
            try (Socket ignored = testServer.accept()) {
                Thread.sleep(TIMEOUT_MS * 2L);
            } catch (Exception e) {
                // the test closes the server socket at the end
            }
        });
        server.start();

        try (InputStream truststore = getClass().getResourceAsStream("/tls/client-truststore.p12")) {
            assertThrows(SocketTimeoutException.class, () -> TlsClientSocketFactory.connect(
                    "localhost", testServer.getLocalPort(), 500, truststore, PASSWORD.toCharArray()));
        }
    }

    @Test
    void wrongTrustFilePasswordGivesClearError() throws IOException {
        try (InputStream truststore = getClass().getResourceAsStream("/tls/client-truststore.p12")) {
            assertThrows(TlsConfigurationException.class, () -> TlsClientSocketFactory.connect(
                    "localhost", 9000, TIMEOUT_MS, truststore, "wrong-password".toCharArray()));
        }
    }

    @Test
    void missingTrustFileGivesClearError() {
        assertThrows(TlsConfigurationException.class, () -> TlsClientSocketFactory.connect(
                "localhost", 9000, TIMEOUT_MS, null, PASSWORD.toCharArray()));
    }

    @Test
    void invalidArgumentsAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> TlsClientSocketFactory.connect("", 9000));
        assertThrows(IllegalArgumentException.class, () -> TlsClientSocketFactory.connect("localhost", 0));
        assertThrows(IllegalArgumentException.class, () -> TlsClientSocketFactory.connect("localhost", 70000));
    }


    // Helpers

    /**
     * Builds a TLS 1.3 test server on a free port with the given key file of the test resources.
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
                // expected in the tests where the client refuses the server
            }
        });
        thread.start();
        return thread;
    }
}