package org.tourette.doctor.infrastructure.network;

import org.tourette.doctor.infrastructure.security.TlsClientSocketFactory;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.EOFException;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

/**
 * TCP connection between the doctor application and the hospital server, always encrypted with TLS 1.3.
 * <p>
 * Message framing (the same as the patient application): every message is ONE JSON object in ONE line, and the line
 * break "\n" marks the end of the message. The text is sent as UTF-8.
 * <p>
 * The protocol is request-response: the doctor application sends one request and the server sends exactly one
 * answer. That is why the only method to talk to the server is {@link #sendAndReceive(String)}: it sends the request
 * and reads its answer as one single step (it is synchronized), so two requests can never mix their answers.
 * <p>
 * Robustness: if the server does not answer in {@link #READ_TIMEOUT_MS} ms, or the connection fails in the middle,
 * the connection is closed. A late answer would otherwise be read as the answer to the NEXT request.
 */
public class DoctorServerConnection implements AutoCloseable {

    /** Port of the hospital server (the same default as ServerMain and AdminApp) */
    public static final int DEFAULT_PORT = 9000;

    /** Longest time we wait for one answer. A whole signal (60,000 values) arrives in much less than one second */
    public static final int READ_TIMEOUT_MS = 30000;

    private final String serverAddress;
    private final int serverPort;
    private final SocketOpener socketOpener;

    private Socket socket;
    private BufferedReader reader;
    private BufferedWriter writer;

    /**
     * Creates the socket of the connection. The application always uses TlsClientSocketFactory::connect (TLS 1.3);
     * DoctorServerConnectionTest uses Socket::new (plain TCP) to test the framing without certificates.
     */
    @FunctionalInterface
    interface SocketOpener {
        Socket open(String host, int port) throws IOException;
    }

    /**
     * @param serverAddress name or IP address of the computer of the server, for example "localhost" or "192.168.1.20"
     * @param serverPort    port of the server (normally {@link #DEFAULT_PORT})
     */
    public DoctorServerConnection(String serverAddress, int serverPort) {
        this(serverAddress, serverPort, TlsClientSocketFactory::connect);
    }

    /**
     * Package-private on purpose: only the tests of this package can choose another way to open the socket.
     * The application cannot turn TLS off.
     */
    DoctorServerConnection(String serverAddress, int serverPort, SocketOpener socketOpener) {
        if (serverAddress == null || serverAddress.isBlank()) {
            throw new IllegalArgumentException("The server address is required");
        }
        if (serverPort < 1 || serverPort > 65535) {
            throw new IllegalArgumentException("The port must be between 1 and 65535");
        }
        this.serverAddress = serverAddress.trim();
        this.serverPort = serverPort;
        this.socketOpener = Objects.requireNonNull(socketOpener, "The socket opener cannot be null");
    }

    /**
     * Opens the connection: TCP connection + TLS handshake (the server certificate is checked against our truststore).
     * @throws IOException if the server cannot be reached or its identity cannot be verified
     */
    public synchronized void connect() throws IOException {
        if (isConnected()) {
            throw new IllegalStateException("Already connected to the hospital server");
        }
        socket = socketOpener.open(serverAddress, serverPort);
        try {
            socket.setSoTimeout(READ_TIMEOUT_MS); // readLine() will not wait forever
            reader = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
            writer = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8));
        } catch (IOException e) {
            close(); // do not keep a half-open connection
            throw e;
        }
    }

    /** @return true if the connection is open */
    public synchronized boolean isConnected() {
        return socket != null && socket.isConnected() && !socket.isClosed();
    }

    /**
     * Sends one request and waits for its answer.
     *
     * @param jsonRequest one JSON object without line breaks (DoctorProtocol never writes line breaks)
     * @return the answer of the server (one JSON line without the "\n")
     * @throws IOException if the connection fails, the server closes it or does not answer in time. In all these
     *                     cases the connection is closed, and the doctor must log in again.
     */
    public synchronized String sendAndReceive(String jsonRequest) throws IOException {
        if (!isConnected()) {
            throw new IllegalStateException("Not connected to the hospital server");
        }
        if (jsonRequest == null || jsonRequest.isBlank() || jsonRequest.contains("\n") || jsonRequest.contains("\r")) {
            // readLine() on the server stops at a line break, so a message with one would arrive cut in two
            throw new IllegalArgumentException("A message must be one non-empty line");
        }
        try {
            writer.write(jsonRequest);
            writer.write('\n');
            writer.flush();

            String answer = reader.readLine(); // SocketTimeoutException after READ_TIMEOUT_MS
            if (answer == null) {
                throw new EOFException("The hospital server closed the connection");
            }
            return answer;
        } catch (IOException e) {
            close(); // after a failure the request-answer order is not reliable any more
            throw e;
        }
    }

    /** Closes the connection (it is safe to call it several times) */
    @Override
    public synchronized void close() {
        try {
            if (socket != null) {
                socket.close(); // also closes the reader and the writer
            }
        } catch (IOException e) {
            // Nothing else to do: the connection is discarded anyway
        } finally {
            socket = null;
            reader = null;
            writer = null;
        }
    }

    public String getServerAddress() {
        return serverAddress;
    }

    public int getServerPort() {
        return serverPort;
    }
}
