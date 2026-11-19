package org.tourette.common.network;

import org.tourette.common.exceptions.InvalidMessageException;
import org.tourette.common.exceptions.RequestRejectedException;
import org.tourette.common.exceptions.ServerConnectionException;
import org.tourette.common.exceptions.TelemedicineException;
import org.tourette.common.model.Doctor;
import org.tourette.common.model.PatientProfile;
import org.tourette.common.model.enums.Role;
import org.tourette.common.protocol.Command;
import org.tourette.common.protocol.ErrorCode;
import org.tourette.common.protocol.Message;
import org.tourette.common.protocol.Payloads;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * The client's side of the connection: the ONLY class of the apps that talks to the server.
 * <p>
 * The controllers call normal Java methods ({@link #login}, {@link #listDoctors()}...) that return
 * normal Java objects. Inside, every method sends one protocol line and reads the one answer line.
 * The apps never open the database: only the server does
 * <p>
 * Errors:
 * <ul>
 *   <li>{@link RequestRejectedException}: the server answered ERROR (wrong password, invalid email...).
 *       The connection is still usable. Its message is the server's text, ready to show to the user.</li>
 *   <li>{@link ServerConnectionException}: the server cannot be reached, stopped or did not answer.
 *       The connection is closed and a new one must be opened.</li>
 * </ul>
 * Threads: every call waits for the network, so the GUI must NOT call it on the Swing thread
 * (the window would freeze). Use {@link BackgroundCall}.
 */
public class ServerConnection implements AutoCloseable {

    /** Same port as the server's default */
    public static final int DEFAULT_PORT = 9000;
    //TODO make sure this time settings works
    private static final int CONNECT_TIMEOUT_MS = 5_000;  // give up if the server does not answer the connection
    private static final int ANSWER_TIMEOUT_MS = 15_000;  // give up if an answer takes longer than this

    private final Socket socket;
    private final BufferedReader in;
    private final PrintWriter out;

    /**
     * Opens the connection with the server
     * @param host IP address or name of the server computer, for example: "localhost" or "192.168.1.20"
     * @param port usually {@link #DEFAULT_PORT}
     * @throws ServerConnectionException if the server cannot be reached
     */
    public ServerConnection(String host, int port) throws ServerConnectionException {
        try {
            socket = new Socket();
            socket.connect(new InetSocketAddress(host, port), CONNECT_TIMEOUT_MS);
            socket.setSoTimeout(ANSWER_TIMEOUT_MS);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
            out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
        } catch (IOException e) {
            throw new ServerConnectionException("Cannot connect to the server at " + host + ":" + port
                    + ". Is the server running and is the address right?", e);
        }
    }

    // Account (both apps)

    /**
     * @return the user's id, role, name and surname
     * @throws RequestRejectedException  AUTH_FAILED (wrong user or password) or ACCOUNT_PENDING (doctor not approved yet)
     * @throws ServerConnectionException if the connection fails
     */
    public LoginResult login(String username, String password) throws TelemedicineException {
        Message answer = request(Command.LOGIN, username, password);
        try {
            return new LoginResult(answer.getIntField(0), Role.valueOf(answer.getField(1)),
                    answer.getField(2), answer.getField(3));
        } catch (IllegalArgumentException e) {
            throw new InvalidMessageException("Unknown role received from the server", e);
        }
    }

    /**
     * @param phone       may be empty
     * @param dateOfBirth yyyy-MM-dd, may be empty
     * @return the id of the new patient
     * @throws RequestRejectedException USER_EXISTS or INVALID_DATA (the message names the wrong field)
     */
    public int registerPatient(String username, String password, String name, String surname, String gender,
                               String email, String phone, String dateOfBirth) throws TelemedicineException {
        return request(Command.REGISTER_PATIENT, username, password, name, surname, gender, email,
                phone, dateOfBirth).getIntField(0);
    }

    /**
     * The doctor cannot log in until the administrator approves the account.
     * @return the id of the new doctor
     * @throws RequestRejectedException USER_EXISTS or INVALID_DATA
     */
    public int registerDoctor(String username, String password, String name, String surname, String email,
                              String specialty, String gender) throws TelemedicineException {
        return request(Command.REGISTER_DOCTOR, username, password, name, surname, email, specialty, gender)
                .getIntField(0);
    }

    /** @throws RequestRejectedException AUTH_FAILED if the current password is wrong, INVALID_DATA if the new one is too short */
    public void changePassword(String username, String currentPassword, String newPassword) throws TelemedicineException {
        request(Command.CHANGE_PASSWORD, username, currentPassword, newPassword);
    }

    /** Logs out; the server then closes the connection, so this object cannot be used any more. */
    public void logout() throws TelemedicineException {
        try {
            request(Command.LOGOUT);
        } finally {
            close();
        }
    }

    // Patient app

    /** @return the logged in patient's personal data */
    public PatientProfile getMyPatientProfile() throws TelemedicineException {
        return Payloads.patientProfileFromFields(request(Command.GET_MY_PROFILE));
    }

    /**
     * Saves the patient's new personal data (gender and username cannot be changed).
     *
     * @param dateOfBirth may be null
     */
    public void updateMyProfile(String name, String surname, String email, String phone, LocalDate dateOfBirth)
            throws TelemedicineException {
        request(Command.UPDATE_MY_PROFILE, name, surname, email, phone == null ? "" : phone,
                dateOfBirth == null ? "" : dateOfBirth.toString());
    }

    /** @return the approved doctors a patient can choose */
    public List<Doctor> listDoctors() throws TelemedicineException {
        return Payloads.doctorListFromFields(request(Command.LIST_DOCTORS));
    }

    /** @throws RequestRejectedException NOT_FOUND if that doctor does not exist or is not approved */
    public void assignDoctor(int doctorId) throws TelemedicineException {
        request(Command.ASSIGN_DOCTOR, String.valueOf(doctorId));
    }

    /** @return the patient's doctor, or an empty Optional if the patient has not chosen one yet */
    public Optional<Doctor> getMyDoctor() throws TelemedicineException {
        try {
            return Optional.of(Payloads.doctorFromFields(request(Command.GET_MY_DOCTOR), 0));
        } catch (RequestRejectedException e) {
            if (e.getErrorCode() == ErrorCode.NOT_FOUND) {
                return Optional.empty(); // a normal situation, not an error
            }
            throw e;
        }
    }

    //Doctor app

    /** @return the logged in doctor's own data */
    public Doctor getMyDoctorProfile() throws TelemedicineException {
        return Payloads.doctorFromFields(request(Command.GET_MY_PROFILE), 0);
    }

    //Sending and receiving

    /**
     * Sends one request and waits for its answer. It is public so new commands can be tried
     * before they get their own method.
     * synchronized: if two background tasks used the connection at the same time, their
     * requests and answers could get mixed.
     *
     * @param fields a variable number of text fields (varargs). You can pass zero, one, or multiple Strings separated by commas depending on what the Command requires
     * @return the OK answer (its fields depend on the command)
     * @throws RequestRejectedException  if the server answered ERROR
     * @throws ServerConnectionException if the connection fails or the server is stopping
     * @throws InvalidMessageException   if the answer does not follow the protocol
     */
    public synchronized Message request(Command command, String... fields) throws TelemedicineException {
        if (isClosed()) {
            throw new ServerConnectionException("The connection with the server is closed. Please log in again.");
        }
        String line;
        try {
            out.println(new Message(command, fields).toLine());
            line = in.readLine(); // waits for the answer (at most ANSWER_TIMEOUT_MS)
        } catch (SocketTimeoutException e) {
            close();
            throw new ServerConnectionException("The server did not answer in time", e);
        } catch (IOException e) {
            close();
            throw new ServerConnectionException("The connection with the server was lost", e);
        }
        if (line == null) {
            close();
            throw new ServerConnectionException("The server closed the connection");
        }
        Message answer = Message.parse(line);
        switch (answer.getCommand()) {
            case OK:
                return answer;
            case ERROR:
                throw toException(answer);
            case SERVER_SHUTDOWN:
                close();
                throw new ServerConnectionException("The server has been stopped by the administrator");
            default:
                throw new InvalidMessageException("Unexpected answer from the server: " + answer.getCommand());
        }
    }

    /** ERROR;code;text -> RequestRejectedException with that code and text */
    private static RequestRejectedException toException(Message error) throws InvalidMessageException {
        ErrorCode code;
        try {
            code = ErrorCode.valueOf(error.getField(0));
        } catch (IllegalArgumentException e) {
            code = ErrorCode.INTERNAL_ERROR; // a newer server could send a code this client does not know
        }
        String text = error.getFieldCount() > 1 ? error.getField(1) : code.name();
        return new RequestRejectedException(code, text);
    }

    public boolean isClosed() {
        return socket.isClosed();
    }

    /** Closes the socket. Safe to call more than once. */
    @Override
    public void close() {
        try {
            socket.close();
        } catch (IOException e) {
            //Nothing  can be done the connection is gone anyway

        }
    }
}
