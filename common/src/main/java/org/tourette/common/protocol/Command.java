package org.tourette.common.protocol;

import org.tourette.common.exceptions.InvalidMessageException;

/**
 * Every action that can travel through the socket between the clients and the server
 * <p>
 * Each message is ONE line of UTF-8 text: the command name first, then its fields,
 * separated by ';'
 * <p>
 * Rule of the conversation: the client sends one request and the server always answers
 * with exactly one "OK" or "ERROR" line.
 * Only "SERVER_SHUTDOWN" is sent by the server without a request.
 */
public enum Command {

    // Session: For patients and doctors

    /**
     * Client to server: {@code REGISTER_PATIENT;username;password;name;surname;gender;email;phone;dateOfBirth}.
     * Phone and date of birth (yyyy-MM-dd) may be empty. Answer: OK;userId
     */
    REGISTER_PATIENT,
    /**
     * Client to server: {@code REGISTER_DOCTOR;username;password;name;surname;email;specialty;gender}.
     * The account starts PENDING_APPROVAL until the administrator approves it. Answer: OK;userId
     */
    REGISTER_DOCTOR,
    /** Client to server: {@code LOGIN;username;password}. Answer: OK;userId;role;name;surname */
    LOGIN,
    /** Client to server: {@code LOGOUT}. Answer: OK. The server then closes the connection. */
    LOGOUT,

    // Patient client

    /** Client to server: {@code SEND_SYMPTOMS;<symptom form fields>}. Answer: OK;reportId */
    SEND_SYMPTOMS,
    /** Client to server: {@code START_RECORDING;samplingRate;channels}. Answer: OK;recordingId */
    START_RECORDING,
    /** Client to server: {@code SIGNAL_DATA;firstSampleNumber;emg,ecg;emg,ecg;...} (a block of samples). Answer: OK */
    SIGNAL_DATA,
    /** Client to server: {@code STOP_RECORDING}. Answer: OK;numberOfSamplesSaved */
    STOP_RECORDING,

    // Doctor client

    /** Client to server: {@code LIST_PATIENTS}. Answer: OK;id,name,surname;id,name,surname;... */
    LIST_PATIENTS,
    /** Client to server: {@code GET_SYMPTOM_REPORTS;patientId}. Answer: OK;<one field per report> */
    GET_SYMPTOM_REPORTS,
    /** Client to server: {@code LIST_RECORDINGS;patientId}. Answer: OK;<one field per recording> */
    LIST_RECORDINGS,
    /** Client to server: {@code GET_RECORDING;recordingId}. Answer: OK;<samples> */
    GET_RECORDING,
    /** Client to server: {@code ADD_NOTE;patientId;text}. Answer: OK;noteId */
    ADD_NOTE,

    // Answers and server messages

    /** Server to client: the request worked; the fields depend on the request. */
    OK,
    /** Server to client: {@code ERROR;errorCode;message} */
    ERROR,
    /** Server to client, without a request: the server is closing; the client must disconnect. */
    SERVER_SHUTDOWN;

    /**
     * Converts the first word of a received line into a Command.
     * Unlike {@link #valueOf(String)}, it throws our own checked exception,
     * so an unknown command from the network can never crash the server.
     *
     * @param name text received, for example: "LOGIN"
     * @return the matching command
     * @throws InvalidMessageException if no command has that name
     */
    public static Command fromName(String name) throws InvalidMessageException {
        for (Command command : values()) {
            if (command.name().equals(name)) {
                return command;
            }
        }
        throw new InvalidMessageException("Unknown command: '" + name + "'");
    }
}
