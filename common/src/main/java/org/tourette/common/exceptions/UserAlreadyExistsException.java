package org.tourette.common.exceptions;

/**
 * Thrown when someone tries to register with a username that is already taken
 */
public class UserAlreadyExistsException extends TelemedicineException {

    private static final long serialVersionUID = 1L;

    /** The username that was already taken */
    private final String username;

    /**
     * @param username the username that was already taken
     */
    public UserAlreadyExistsException(String username) {
        super("The username '" + username + "' is already taken");
        this.username = username;
    }

    public String getUsername() {
        return username;
    }
}
