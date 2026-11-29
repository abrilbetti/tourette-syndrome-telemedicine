package org.tourette.doctor.exceptions;

/**
 * Thrown when an answer of the server does not follow the TicTrack protocol: it is not valid JSON, it is the answer
 * to another action, a field is missing or has a wrong type or value.
 * <p>
 * It is different from RequestRejectedException: here the answer itself is wrong (a bug or a wrong program on the
 * other side), so the doctor application closes the connection, because the next answers could be out of order.
 */
public class DoctorProtocolException extends Exception {

    private static final long serialVersionUID = 1L;

    public DoctorProtocolException(String message) {
        super(message);
    }

    public DoctorProtocolException(String message, Throwable cause) {
        super(message, cause);
    }
}