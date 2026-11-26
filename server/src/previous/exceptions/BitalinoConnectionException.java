package org.tourette.common.exceptions;

/**
 * Thrown in the patient client when the BITalino cannot be used: device switched off,
 * not paired, wrong MAC address or port, or connection lost in the middle of a recording.
 * It wraps the error of the BITalino library as its cause.
 */
public class BitalinoConnectionException extends TelemedicineException {

    private static final long serialVersionUID = 1L;

    public BitalinoConnectionException(String message) {
        super(message);
    }

    public BitalinoConnectionException(String message, Throwable cause) {
        super(message, cause);
    }
}
