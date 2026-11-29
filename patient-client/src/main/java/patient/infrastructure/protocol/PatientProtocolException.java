package patient.infrastructure.protocol;

import java.util.Objects;

/**
 * This class represents an exception associated with a particular protocol error type.
 */
public class PatientProtocolException extends Exception {
    private static final long serialVersionUID = 1L;
    // PatientProtocolException extends Exception, which extends Throwable which implements the Serializable interface.
    // serialVersionUID is a version identifier used by Java's native serialization mechanism to verify compatibility
    //between the class used to serialize an object and the class used to reconstruct it.
    // Since our application uses JSON-based text protocol, we are not going to use Java native serialization.
    // However, explicitly declaring it is considered good practice for serializable classes because it provides control
    //over their serialization version and prevents corresponding IDE warnings

    private final PatientProtocolErrorTypes errorType; // the category of the unexpected protocol error

    /**
     * Constructor that creates a protocol exception using the predefined message associated with the error type.
     * @param errorType category of the unexpected protocol error
     */
    public PatientProtocolException(PatientProtocolErrorTypes errorType) {
        super(errorType.getMessage()); // getMessage() already rejects a null error type
        this.errorType = errorType;
    }

    /**
     * Constructor that creates a protocol exception with a specific message describing the detected protocol validation.
     * @param errorType category of the unexpected protocol error
     * @param message message detailing the unexpected event that occurred
     */
    public PatientProtocolException(PatientProtocolErrorTypes errorType, String message) {
        super(message);
        // Guard clause
        Objects.requireNonNull(errorType);
        this.errorType = errorType;
    }

    /**
     * Constructor that creates a protocol exception with a specific message while preserving the original cause.
     * @param errorType category of the unexpected protocol error
     * @param cause original exception that caused the protocol error
     */
    public PatientProtocolException(PatientProtocolErrorTypes errorType, Throwable cause) {
        super(errorType.getMessage(), cause); // getMessage() already rejects a null error type
        this.errorType = errorType;
    }


    public PatientProtocolErrorTypes getErrorType() {
        return errorType;
    }
}
