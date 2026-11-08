package org.tourette.common.exceptions;

/**
 * Base class of every custom exception of the Tourette telemedicine system.
 */
public class TelemedicineException extends Exception {

    // Exceptions are Serializable; a fixed version id avoids compatibility warnings
    private static final long serialVersionUID = 1L;

    /**
     * @param message clear description of the problem, shown to the user
     */
    public TelemedicineException(String message) {
        super(message);
    }

    /**
     * @param message clear description of the problem, shown to the user
     * @param cause   original low-level exception (IOException, SQLException...), kept for debugging
     */
    public TelemedicineException(String message, Throwable cause) {
        super(message, cause);
    }
}