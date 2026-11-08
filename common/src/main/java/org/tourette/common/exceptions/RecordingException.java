package org.tourette.common.exceptions;

/**
 * Thrown when a recording is used in the wrong order, for example a second
 * start while already recording, a stop without a start, or a signal file that already exist
 */
public class RecordingException extends TelemedicineException {

    private static final long serialVersionUID = 1L;

    public RecordingException(String message) {
        super(message);
    }

    public RecordingException(String message, Throwable cause) {
        super(message, cause);
    }
}
