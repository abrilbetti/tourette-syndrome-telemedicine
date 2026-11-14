package org.tourette.common.protocol;

/**
 * Codes sent in an {@code ERROR} answer, so the client knows WHAT failed
 * and can show the right message or react (for example, ask for the password again).
 * Example of an error line: {@code ERROR;AUTH_FAILED;Wrong username or password}
 */
public enum ErrorCode {
    /** Wrong username or password (AuthenticationException on the server) */
    AUTH_FAILED,
    //it is for the doctors to not stay on wrong password
    /** Right password, but the doctor account has not been approved by the administrator yet (AccountPendingException) */
    ACCOUNT_PENDING,
    /** The command needs a logged-in user and nobody has logged in on this connection */
    NOT_LOGGED_IN,
    /** The logged in user's role cannot use this command, for example: a doctor sending ASSIGN_DOCTOR (PermissionDeniedException) */
    FORBIDDEN,
    /** Register with a username that already exists (UserAlreadyExistsException) */
    USER_EXISTS,
    /** A field has a wrong value, e.g. severity 7 (InvalidInputException) */
    INVALID_DATA,
    /** The line does not follow the protocol (InvalidMessageException) */
    INVALID_MESSAGE,
    /** The requested patient, report or recording does not exist (NotFoundException) */
    NOT_FOUND,
    /** Recording commands in the wrong order (RecordingException) */
    RECORDING_ERROR,
    /** Database or file problem on the server (StorageException) */
    STORAGE_FAILURE,
    /** Any other unexpected problem on the server */
    INTERNAL_ERROR
}

