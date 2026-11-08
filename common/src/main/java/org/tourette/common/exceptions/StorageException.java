package org.tourette.common.exceptions;

/**
 * Thrown in the server when reading or writing the database or a signal file fails.
 */
public class StorageException extends TelemedicineException {

    private static final long serialVersionUID = 1L;

    public StorageException(String message) {
        super(message);
    }

    public StorageException(String message, Throwable cause) {
        super(message, cause);
    }
}