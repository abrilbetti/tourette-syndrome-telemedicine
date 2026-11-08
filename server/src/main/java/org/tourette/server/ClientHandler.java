package org.tourette.server;

import org.tourette.common.exceptions.InvalidMessageException;
import org.tourette.common.protocol.Command;
import org.tourette.common.protocol.ErrorCode;
import org.tourette.common.protocol.Message;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

/**
 * Serves ONE connected client in its own thread.
 * <p>
 * It reads one line (request), answers with one line (OK or ERROR), and repeats until the
 * client sends LOGOUT, closes the connection, or the server stops. Any problem with this
 * client only ends this thread: the server and the other clients keep working.
 */
public class ClientHandler implements Runnable {

    private final Socket socket;
    private final TelemedicineServer server;
    private final int clientNumber;
    private final BufferedReader in;
    private final PrintWriter out;

    /**
     * Opens the text streams of the socket (UTF-8, one message per line).
     *
     * @throws IOException if the streams of the socket cannot be opened
     */
    public ClientHandler(Socket socket, TelemedicineServer server, int clientNumber) throws IOException {
        this.socket = socket;
        this.server = server;
        this.clientNumber = clientNumber;
        // Decorators: bytes -> characters (UTF-8) -> lines (BufferedReader / PrintWriter)
        this.in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
        this.out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
    }

    @Override
    public void run() {
        try {
            String line;
            // readLine() blocks until a line arrives; it returns null when the client closes the connection
            while ((line = in.readLine()) != null) {
                Message request;
                try {
                    request = Message.parse(line);
                } catch (InvalidMessageException e) {
                    // A wrong line is answered with an error; the connection stays open
                    send(error(ErrorCode.INVALID_MESSAGE, e.getMessage()));
                    continue;
                }
                send(handle(request));
                if (request.getCommand() == Command.LOGOUT) {
                    break;
                }
            }
        } catch (IOException e) {
            if (server.isRunning()) {
                // Client killed, network cable pulled, Wi-Fi lost... (SocketException: Connection reset)
                TelemedicineServer.log("Connection with client " + clientNumber + " lost: " + e.getMessage());
            }
            // If the server is stopping, the socket was closed on purpose by shutdown(): nothing to report
        } finally {
            closeSocket();
            server.removeClient(this);
        }
    }

    /**
     * Decides the answer to one request. Each command will get its own method
     * as we implement it (login, symptoms, recordings...).
     */
    private Message handle(Message request) {
        TelemedicineServer.log("Client " + clientNumber + " -> " + request.getCommand());
        return switch (request.getCommand()) {
            case LOGOUT -> new Message(Command.OK);
            default -> error(ErrorCode.INTERNAL_ERROR, request.getCommand() + " is not implemented yet");
        };
    }

    /**
     * Sends one message to this client.
     * synchronized: the client thread (answers) and the thread that stops the server
     * (SERVER_SHUTDOWN) could otherwise write at the same time and mix their lines.
     */
    synchronized void send(Message message) {
        out.println(message.toLine());
    }

    /** Called by the server when it stops: warns the client and closes the connection. */
    void shutdown() {
        send(new Message(Command.SERVER_SHUTDOWN));
        closeSocket(); // readLine() in run() then fails and the thread ends
    }

    private void closeSocket() {
        try {
            socket.close();
        } catch (IOException e) {
            TelemedicineServer.log("Error closing client " + clientNumber + ": " + e.getMessage());
        }
    }

    private static Message error(ErrorCode code, String text) {
        return new Message(Command.ERROR, code.name(), text);
    }

    public int getClientNumber() {
        return clientNumber;
    }
}
