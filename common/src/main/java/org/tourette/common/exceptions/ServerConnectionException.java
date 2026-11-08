package org.tourette.common.exceptions;

/**
 * Thrown in the clients when the server cannot be reached, the connection is lost
 * in the middle of an operation, or the server takes too long to answer
 */
public class ServerConnectionException extends TelemedicineException {

    private static final long serialVersionUID = 1L;

    public ServerConnectionException(String message) {
        super(message);
    }

    public ServerConnectionException(String message, Throwable cause) {
        super(message, cause);
    }
}