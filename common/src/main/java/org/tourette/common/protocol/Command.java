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
    /**
     * Client to server: {@code CHANGE_PASSWORD;username;currentPassword;newPassword}. Answer: OK.
     * No login needed (it is used from the login screen), but the current password must be right.
     * TODO maybe this must be changed because in case you forgot the password you cannot change it
     */
    CHANGE_PASSWORD,
    /**
     * Client to server: {@code GET_MY_PROFILE}. Needs login. Answer for a patient:
     * {@code OK;id;name;surname;gender;email;phone;dateOfBirth;assignedDoctorId} (see Payloads.patientProfileToFields).
     * Answer for a doctor: {@code OK;id;name;surname;email;specialty;gender} (see Payloads.doctorToFields).
     */
    GET_MY_PROFILE,

    // Patient client

    /** Client to server: {@code UPDATE_MY_PROFILE;name;surname;email;phone;dateOfBirth}. Patients only. Answer: OK */
    UPDATE_MY_PROFILE,
    /**
     * Client to server: {@code LIST_DOCTORS}. Patients only. Answer: OK followed by 6 fields per APPROVED doctor:
     * {@code OK;id;name;surname;email;specialty;gender;id;name;...} (see Payloads.DOCTOR_FIELD_COUNT)
     */
    LIST_DOCTORS,
    /** Client to server: {@code ASSIGN_DOCTOR;doctorId}. Patients only. Answer: OK, or ERROR;NOT_FOUND */
    ASSIGN_DOCTOR,
    /**
     * Client to server: {@code GET_MY_DOCTOR}. Patients only. Answer: {@code OK;id;name;surname;email;specialty;gender},
     * or ERROR;NOT_FOUND when the patient has not chosen a doctor yet
     */
    GET_MY_DOCTOR,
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
    // TODO CHANGE THESE 3 FOR GET_MEDICAL_REPORT & GET_MONITORING_SESSIONS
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
