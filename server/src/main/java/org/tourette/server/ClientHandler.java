package org.tourette.server;

import org.tourette.common.exceptions.AccountPendingException;
import org.tourette.common.exceptions.AuthenticationException;
import org.tourette.common.exceptions.InvalidInputException;
import org.tourette.common.exceptions.InvalidMessageException;
import org.tourette.common.exceptions.StorageException;
import org.tourette.common.exceptions.TelemedicineException;
import org.tourette.common.exceptions.UserAlreadyExistsException;
import org.tourette.common.protocol.Command;
import org.tourette.common.protocol.ErrorCode;
import org.tourette.common.protocol.Message;
import org.tourette.server.model.UserAccount;
import org.tourette.server.security.AuthenticationService;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

/**
 *  * Serves ONE connected client in its own thread.
 *  * <p>
 *  * It reads one line (request), answers with one line (OK or ERROR), and repeats until the
 *  * client sends LOGOUT, closes the connection, or the server stops. Any problem with this
 *  * client only ends this thread: the server and the other clients keep working.
 *
 * Each handler remembers who is logged in on its own connection ({@link #loggedUser}).
 */
public class ClientHandler implements Runnable {

    private final Socket socket;
    private final TelemedicineServer server;
    private final AuthenticationService authService;
    private final int clientNumber;
    private final BufferedReader in;
    private final PrintWriter out;

    /** User logged in on this connection; null until LOGIN succeeds */
    private UserAccount loggedUser;

    /**
     * Opens the text streams of the socket (UTF-8, one message per line).
     * @throws IOException if the streams of the socket cannot be opened
     */
    public ClientHandler(Socket socket, TelemedicineServer server, AuthenticationService authService, int clientNumber)
            throws IOException {
        this.socket = socket;
        this.server = server;
        this.authService = authService;
        this.clientNumber = clientNumber;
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
                    // A wrong line is answered with an error and the connection stays open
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
                // network cable pulled, Wi-Fi lost etc
                TelemedicineServer.log("Connection with client " + clientNumber + " lost: " + e.getMessage());
            }
            // If the server is stopping, the socket was closed on purpose by shutdown(): nothing to report
        } finally {
            closeSocket();
            server.removeClient(this);
        }
    }

    /**
     * Decides the answer to one request. Every exception of ours is turned into an ERROR
     * line with its ErrorCode, so the client always gets an answer and the thread never dies.
     */
    private Message handle(Message request) {
        TelemedicineServer.log("Client " + clientNumber + " -> " + request.getCommand());
        try {
            return switch (request.getCommand()) {
                case REGISTER_PATIENT -> registerPatient(request);
                case REGISTER_DOCTOR -> registerDoctor(request);
                case LOGIN -> login(request);
                case LOGOUT -> logout();
                default -> loggedUser == null
                        ? error(ErrorCode.NOT_LOGGED_IN, "Please log in first")
                        : error(ErrorCode.INTERNAL_ERROR, request.getCommand() + " is not implemented yet");
            };
        } catch (AccountPendingException e) {
            // must be caught BEFORE AuthenticationException, because it is a subclass of it
            return error(ErrorCode.ACCOUNT_PENDING, e.getMessage());
        } catch (AuthenticationException e) {
            return error(ErrorCode.AUTH_FAILED, e.getMessage());
        } catch (UserAlreadyExistsException e) {
            return error(ErrorCode.USER_EXISTS, e.getMessage());
        } catch (InvalidInputException e) {
            return error(ErrorCode.INVALID_DATA, e.getMessage());
        } catch (InvalidMessageException e) {
            return error(ErrorCode.INVALID_MESSAGE, e.getMessage());
        } catch (StorageException e) {
            // the technical cause stays in the server log and the client gets a clear message
            TelemedicineServer.log("Storage error for client " + clientNumber + ": " + e.getMessage()
                    + (e.getCause() != null ? " (" + e.getCause().getMessage() + ")" : ""));
            return error(ErrorCode.STORAGE_FAILURE, "The server could not read or save the data");
        } catch (TelemedicineException e) {
            return error(ErrorCode.INTERNAL_ERROR, e.getMessage());
        }
    }

    /** REGISTER_PATIENT;username;password;name;surname;gender;email;phone;dateOfBirth  ->  OK;userId */
    private Message registerPatient(Message request) throws TelemedicineException {
        int userId = authService.registerPatient(
                request.getField(0),  // username
                request.getField(1),  // password
                request.getField(2),  // name
                request.getField(3),  // surname
                request.getField(4),  // gender
                request.getField(5),  // email
                request.getField(6),  // phone (may be empty)
                request.getField(7)); // date of birth (may be empty)
        TelemedicineServer.log("Client " + clientNumber + " registered patient " + request.getField(0) + " (id " + userId + ")");
        return new Message(Command.OK, String.valueOf(userId));
    }

    /** REGISTER_DOCTOR;username;password;name;surname;email;specialty;gender  ->  OK;userId */
    private Message registerDoctor(Message request) throws TelemedicineException {
        int userId = authService.registerDoctor(
                request.getField(0),  // username
                request.getField(1),  // password
                request.getField(2),  // name
                request.getField(3),  // surname
                request.getField(4),  // email
                request.getField(5),  // specialty
                request.getField(6)); // gender
        TelemedicineServer.log("Client " + clientNumber + " registered doctor " + request.getField(0)
                + " (id " + userId + ", waiting for approval)");
        return new Message(Command.OK, String.valueOf(userId));
    }

    /** LOGIN;username;password  ->  OK;userId;role;name;surname */
    private Message login(Message request) throws TelemedicineException {
        UserAccount user = authService.login(request.getField(0), request.getField(1));
        loggedUser = user;
        TelemedicineServer.log("Client " + clientNumber + " logged in as " + user.username() + " (" + user.role() + ")");
        return new Message(Command.OK, String.valueOf(user.id()), user.role().name(), user.name(), user.surname());
    }

    /** LOGOUT  ->  OK (then run() closes the connection) */
    private Message logout() {
        loggedUser = null;
        return new Message(Command.OK);
    }

    /**
     * Sends one message to this client.
     * synchronized: the client thread (answers) and the thread that stops the server
     * (SERVER_SHUTDOWN) could otherwise write at the same time and mix their lines
     */
    synchronized void send(Message message) {
        out.println(message.toLine());
    }

    /** used by the server when it stops: warns the client and closes the connection */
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
