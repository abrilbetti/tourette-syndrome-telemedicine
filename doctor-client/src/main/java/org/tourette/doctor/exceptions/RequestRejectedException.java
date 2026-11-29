package org.tourette.doctor.exceptions;

/**
 * Thrown when the server answers a request with status ERROR, for example "Wrong username or password" or
 * "Your account is waiting for the approval of the administrator". The message is the "info" text of the server,
 * written for the user, so the application can show it in a dialog.
 * <p>
 * The connection is still fine after this exception: the doctor can correct the data and try again.
 */
public class RequestRejectedException extends Exception {

    private static final long serialVersionUID = 1L;

    private final String action;

    /**
     * @param action action of the rejected request, for example DOCTOR_LOGIN
     * @param info   explanation sent by the server in the "info" field
     */
    public RequestRejectedException(String action, String info) {
        super(info);
        this.action = action;
    }

    /** @return the action of the rejected request */
    public String getAction() {
        return action;
    }
}
