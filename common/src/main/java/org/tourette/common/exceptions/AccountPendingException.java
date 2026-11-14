package org.tourette.common.exceptions;

/**
 * Thrown when a doctor logs in with the right password but the administrator
 * has not approved the account yet. It is a special case of a failed login
 */
public class AccountPendingException extends AuthenticationException {

    private static final long serialVersionUID = 1L;

    public AccountPendingException(String message) {
        super(message);
    }
}
