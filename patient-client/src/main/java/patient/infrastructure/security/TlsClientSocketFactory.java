package patient.infrastructure.security;

import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLHandshakeException;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.TrustManagerFactory;
import java.io.IOException;
import java.io.InputStream;
import java.net.InetSocketAddress;
import java.net.SocketTimeoutException;
import java.security.GeneralSecurityException;
import java.security.KeyStore;
import java.util.Arrays;

/**
 * Opens the TLS connection from the application to the hospital server.
 *
 * The application only trusts ONE certificate: the TicTrack server certificate stored in client-truststore.p12.
 * During the handshake the server proves that it owns the matching RSA private key. A program that pretends to
 * be the server (a "man in the middle") does not have that private key, so the handshake fails and no data is sent.
 * After the handshake, all messages are encrypted with AES-GCM using a key agreed with ECDHE, which never travels
 * through the network.
 *
 * The returned SSLSocket is still a Socket, so PatientServerConnection keeps its BufferedReader and BufferedWriter
 * (the decorators) and the JSON protocol exactly as they are.
 *
 * Usage in PatientServerConnection.connect():  socket =TlsClientSocketFactory.connect(serverIPAddress, serverPortNumber);
 */
public final class TlsClientSocketFactory {

    /** The only TLS version we accept: the newest one (TLS 1.3, RFC 8446). */
    public static final String TLS_PROTOCOL = "TLSv1.3";

    /** Location of the trust file inside the application resources (src/main/resources/tls). */
    public static final String TRUSTSTORE_RESOURCE = "/tls/client-truststore.p12";

    /** System property that can replace the default password, for example: java -Dtictrack.truststore.password=... */
    public static final String PASSWORD_PROPERTY = "tictrack.truststore.password";

    /** Environment variable that can replace the default password. */
    public static final String PASSWORD_ENV = "TICTRACK_TRUSTSTORE_PASSWORD";

    /** Maximum time to open the TCP connection and to finish the TLS handshake. */
    public static final int DEFAULT_TIMEOUT_MS = 5000;


    /**
     * Maximum time to wait for the answer of the server after a request. The server answers in milliseconds, so 60 s
     * only passes when the network or the server has a problem (for example, the Wi-Fi is lost while a recording is
     * being sent). Then receiveTextMessage() throws SocketTimeoutException, the NetworkTask closes the connection and
     * the patient can try again, instead of waiting forever.
     */
    public static final int ANSWER_TIMEOUT_MS = 60000;

    // NOTE: the trust file only contains the PUBLIC certificate of the server, so its password is not a secret:
    // it only lets Java check that the file was not modified.
    private static final String DEFAULT_PASSWORD = "TicTrackTLS2026";

    // PKCS12 is the standard format for key files (the same format keytool creates by default)
    private static final String KEYSTORE_TYPE = "PKCS12";

    /**
     * Private constructor: this is a utility class with static methods only.
     */
    private TlsClientSocketFactory() {
    }

    /**
     * Opens a TLS 1.3 connection to the hospital server, trusting only the TicTrack server certificate.
     * @param host IP address or name of the server computer (for example "localhost" or "192.168.1.20")
     * @param port TCP port of the server
     * @return a connected SSLSocket whose handshake has already finished
     * @throws SSLHandshakeException if the server is not the real TicTrack server (unknown certificate)
     * @throws SocketTimeoutException if the server does not answer in time (for example, a server without TLS)
     * @throws TlsConfigurationException if the trust file is missing or cannot be opened
     * @throws IOException if the connection fails for another reason (server off, wrong IP...)
     */
    public static SSLSocket connect(String host, int port) throws IOException {
        try (InputStream truststoreStream = TlsClientSocketFactory.class.getResourceAsStream(TRUSTSTORE_RESOURCE)) {
            if (truststoreStream == null) {
                throw new TlsConfigurationException("The trust file " + TRUSTSTORE_RESOURCE
                        + " was not found. Run tls/generate-tls-keys from the project root.");
            }
            return connect(host, port, DEFAULT_TIMEOUT_MS, truststoreStream, resolvePassword());
        }
    }

    /**
     * Opens a TLS 1.3 connection with a trust file and a timeout given by the caller (used by the tests).
     * @param host IP address or name of the server computer
     * @param port TCP port of the server
     * @param timeoutMs maximum time in milliseconds to connect and to finish the handshake
     * @param truststoreStream content of a PKCS12 file with the certificate(s) to trust
     * @param password password of the trust file; the array is cleared after use
     * @return a connected SSLSocket whose handshake has already finished
     * @throws IOException if the connection or the handshake fails (see the other connect method)
     */
    public static SSLSocket connect(String host, int port, int timeoutMs, InputStream truststoreStream,
                                    char[] password) throws IOException {
        // Guard clauses
        if (host == null || host.isBlank()) {
            throw new IllegalArgumentException("The server address is required");
        }
        if (port < 1 || port > 65535) {
            throw new IllegalArgumentException("The port must be between 1 and 65535");
        }
        if (timeoutMs <= 0) {
            throw new IllegalArgumentException("The timeout must be positive");
        }

        SSLContext context = buildContext(truststoreStream, password);

        // createSocket() without arguments gives an SSLSocket that is not connected yet,
        // so we can connect it with a timeout (new Socket(host, port) has no timeout)
        SSLSocket socket = (SSLSocket) context.getSocketFactory().createSocket();
        try {
            socket.setEnabledProtocols(new String[]{TLS_PROTOCOL}); // refuse TLS 1.2 and older versions

            // NOTE: we do not turn on host name checking (setEndpointIdentificationAlgorithm) because the server
            // IP changes from one computer to another. It is safe because the trust file contains only OUR
            // certificate: the only server that can finish the handshake is the one with our private key.

            socket.connect(new InetSocketAddress(host, port), timeoutMs); // 1. TCP connection
            socket.setSoTimeout(timeoutMs);  // the handshake cannot wait forever
            socket.startHandshake();         // 2. TLS handshake: certificate check+ key agreement
            socket.setSoTimeout(ANSWER_TIMEOUT_MS); // 3. after the handshake, wait for each answer at most 60 s
            return socket;

        } catch (SSLHandshakeException e) {
            closeQuietly(socket);
            SSLHandshakeException friendly = new SSLHandshakeException(
                    "The identity of the hospital server could not be verified. "
                            + "Check that you are connecting to the TicTrack server.");
            friendly.initCause(e);
            throw friendly;

        } catch (SocketTimeoutException e) {
            closeQuietly(socket);
            SocketTimeoutException friendly = new SocketTimeoutException(
                    "The hospital server did not answer the secure connection in " + timeoutMs + " ms. "
                            + "Check the address and that the server is running with TLS.");
            friendly.initCause(e);
            throw friendly;

        } catch (IOException | RuntimeException e) {
            closeQuietly(socket);
            throw e;
        }
    }

    /**
     * Loads the trust file and builds the SSLContext that decides which servers we trust.
     * @param truststoreStream content of the PKCS12 trust file
     * @param password password of the trust file; the array is cleared after use
     * @return an SSLContext that trusts only the certificates of the trust file
     * @throws TlsConfigurationException if the trust file cannot be used
     */
    static SSLContext buildContext(InputStream truststoreStream, char[] password) throws TlsConfigurationException {
        // Guard clauses
        if (truststoreStream == null) {
            throw new TlsConfigurationException("No trust file was given to the TLS client");
        }
        if (password == null) {
            throw new TlsConfigurationException("No password was given for the trust file");
        }

        try {
            // 1. Open the trust file (a wrong password or a damaged file throws an IOException here)
            KeyStore trustStore = KeyStore.getInstance(KEYSTORE_TYPE);
            trustStore.load(truststoreStream, password);

            if (trustStore.size() == 0) {
                throw new TlsConfigurationException("The trust file is empty: it must contain the server certificate");
            }

            // 2. The TrustManagerFactory decides which certificates are accepted: only the ones in this file
            TrustManagerFactory trustManagerFactory = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
            trustManagerFactory.init(trustStore);

            // 3. The SSLContext joins everything; no KeyManagers because the client has no certificate of its own,
            //    and the default SecureRandom (null) is a strong random generator
            SSLContext context = SSLContext.getInstance(TLS_PROTOCOL);
            context.init(null, trustManagerFactory.getTrustManagers(), null);
            return context;

        } catch (TlsConfigurationException e) {
            throw e; // already has a clear message (it is an IOException, so it must be caught before the next block)
        } catch (IOException | GeneralSecurityException e) {
            throw new TlsConfigurationException(
                    "The trust file could not be opened: the password is wrong or the file is damaged", e);
        } finally {
            Arrays.fill(password, '\0'); // do not keep the password in memory longer than needed
        }
    }

    /**
     * Closes the socket without throwing, used when the connection fails half way.
     * @param socket socket to close
     */
    private static void closeQuietly(SSLSocket socket) {
        try {
            socket.close();
        } catch (IOException ignored) {
            // nothing else to do: the original exception is the important one
        }
    }

    /**
     * Chooses the trust file password: first the system property, then the environment variable, then the default.
     * @return the password as a char array (char[] can be cleared after use, a String cannot)
     */
    private static char[] resolvePassword() {
        String fromProperty = System.getProperty(PASSWORD_PROPERTY);
        if (fromProperty != null && !fromProperty.isBlank()) {
            return fromProperty.toCharArray();
        }
        String fromEnvironment = System.getenv(PASSWORD_ENV);
        if (fromEnvironment != null && !fromEnvironment.isBlank()) {
            return fromEnvironment.toCharArray();
        }
        return DEFAULT_PASSWORD.toCharArray();
    }
}