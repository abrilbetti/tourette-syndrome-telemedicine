package org.tourette.common.exceptions;

/**
 * Thrown when a logged-in user asks for something their role is not allowed to do,
 * for example a doctor trying to choose a doctor, or a patient asking for another patient's data.
 * The server answers it with {@code ERROR;FORBIDDEN}.
 */
public class PermissionDeniedException extends TelemedicineException {

    private static final long serialVersionUID = 1L;

    public PermissionDeniedException(String message) {
        super(message);
    }
}
