package org.tourette.common.exceptions;

/**
 * Thrown when a login fails (unknown username or wrong password), including
 * the administrator password requested to stop the server.
 * The message never says which of the two was wrong, so nobody can guess usernames.
 */
public class AuthenticationException extends TelemedicineException {

    private static final long serialVersionUID = 1L;

    public AuthenticationException(String message) {
        super(message);
    }
}
