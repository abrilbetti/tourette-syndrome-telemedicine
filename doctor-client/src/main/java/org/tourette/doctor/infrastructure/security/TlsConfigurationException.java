package org.tourette.doctor.infrastructure.security;


import java.io.IOException;

/**
 * Thrown when the TLS trust file of the application cannot be used: the file is missing, the password is wrong
 * or the file is damaged.
 *
 *  NOTE: it extends IOException on purpose. A connect() method that already declares "throws IOException" (like
 *  PatientServerConnection.connect() in the patient app) can use TlsClientSocketFactory.connect(ip, port) without
 *  changing any other method signature. The controller can still catch this class first to show a specific message.
 *  Same class as patient.infrastructure.security.TlsConfigurationException (copied because there is no common module).
 */
public class TlsConfigurationException extends IOException {

    private static final long serialVersionUID = 1L;

    /**
     * @param message clear explanation of what is wrong with the trust file
     */
    public TlsConfigurationException(String message) {
        super(message);
    }

    /**
     * @param message clear explanation of what is wrong with the trust file
     * @param cause the original exception thrown by the Java security classes
     */
    public TlsConfigurationException(String message, Throwable cause) {
        super(message, cause);
    }
}
