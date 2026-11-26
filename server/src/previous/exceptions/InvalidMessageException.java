package org.tourette.common.exceptions;

/**
 * Thrown when a message received through the socket does not follow our protocol:
 * unknown command, missing fields, or a field with the wrong format.
 * Named InvalidMessageException (not ProtocolException) to avoid a clash with
 * java.net.ProtocolException, which already exists in the JDK.
 */
public class InvalidMessageException extends TelemedicineException {

    private static final long serialVersionUID = 1L;

    public InvalidMessageException(String message) {
        super(message);
    }

    public InvalidMessageException(String message, Throwable cause) {
        super(message, cause);
    }
}
