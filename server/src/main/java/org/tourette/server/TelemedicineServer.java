package org.tourette.server;

import org.tourette.server.security.AuthenticationService;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The hospital server: accepts many clients at the same time, one thread per client.
 * <p>
 * Structure
 * <ol>
 *   <li>A {@link ServerSocket} listens on the port.</li>
 *   <li>The "accept thread" waits in {@code accept()}; each new connection gets its own
 *       {@link ClientHandler} running in a new thread, and the accept thread goes back to waiting.</li>
 *   <li>The connected clients are kept in a thread-safe set, so the server always knows who is
 *       connected (needed to warn the administrator before stopping, Phase 8).</li>
 * </ol>
 */
public class TelemedicineServer {

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final int requestedPort;
    private final AuthenticationService authenticationService;
    private ServerSocket serverSocket;

    // volatile: written by the thread that calls stop(), read by the accept thread
    private volatile boolean running;

    // Thread-safe set: client threads remove themselves while the accept thread adds new ones.
    // A normal HashSet here could be corrupted by those simultaneous changes (race condition).
    private final Set<ClientHandler> connectedClients = ConcurrentHashMap.newKeySet();

    private int clientCounter; // only used by the accept thread, gives each client a number for the logs

    /**
     * @param port        port to listen on; 0 lets the operating system choose a free one (used by the tests)
     * @param authService registration and login logic, shared by all the client threads
     */
    public TelemedicineServer(int port, AuthenticationService authService) {
        this.requestedPort = port;
        this.authenticationService = authService;
    }
    /**
     * Opens the port and starts accepting clients in a background thread.
     * The method returns immediately; the server keeps running until {@link #stop()}.
     *
     * @throws IOException if the port cannot be opened (for example, it is already in use)
     */
    public void start() throws IOException {
        serverSocket = new ServerSocket(requestedPort);
        running = true;
        Thread acceptThread = new Thread(this::acceptLoop, "accept-thread");
        acceptThread.start();
        log("Server listening on port " + getPort());
    }

    /** Waits for clients forever; each client is served by its own thread. */
    private void acceptLoop() {
        while (running) {
            try {
                Socket socket = serverSocket.accept(); // blocks until a client connects
                clientCounter++;
                ClientHandler handler = new ClientHandler(socket, this, authenticationService, clientCounter);
                connectedClients.add(handler);
                log("Client " + clientCounter + " connected from " + socket.getInetAddress().getHostAddress()
                        + " (" + connectedClients.size() + " connected)");
                new Thread(handler, "client-" + clientCounter).start();
            } catch (SocketException e) {
                // stop() closed the ServerSocket: accept() fails on purpose and the loop ends
                if (running) {
                    log("Accept failed: " + e.getMessage());
                }
            } catch (IOException e) {
                // A problem with ONE incoming connection must never stop the whole server
                log("Could not accept a client: " + e.getMessage());
            }
        }
        log("Server stopped accepting clients");
    }

    /**
     * Stops the server: no new clients are accepted, every connected client receives
     * SERVER_SHUTDOWN and its connection is closed.
     */
    public void stop() {
        if (!running) {
            return; // already stopped (or never started): nothing to do
        }
        running = false;
        try {
            if (serverSocket != null) {
                serverSocket.close(); // makes accept() throw, so the accept thread ends
            }
        } catch (IOException e) {
            log("Error closing the server socket: " + e.getMessage());
        }
        for (ClientHandler client : connectedClients) {
            client.shutdown();
        }
        connectedClients.clear();
        log("Server stopped");
    }

    /** Called by a ClientHandler when its client disconnects, normally or not. */
    void removeClient(ClientHandler client) {
        if (connectedClients.remove(client)) {
            log("Client " + client.getClientNumber() + " disconnected (" + connectedClients.size() + " connected)");
        }
    }

    /** @return the port the server is really listening on (useful when it was created with port 0) */
    public int getPort() {
        return serverSocket == null ? requestedPort : serverSocket.getLocalPort();
    }

    /** @return how many clients are connected right now */
    public int getConnectedClientCount() {
        return connectedClients.size();
    }

    public boolean isRunning() {
        return running;
    }

    /** Prints a line with the time and the thread name, so the logs of different clients can be told apart. */
    static void log(String text) {
        System.out.println("[" + LocalTime.now().format(TIME) + "][" + Thread.currentThread().getName() + "] " + text);
    }
}
