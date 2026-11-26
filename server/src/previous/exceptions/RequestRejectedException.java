package org.tourette.common.exceptions;

import org.tourette.common.protocol.ErrorCode;

/**
 * Client side: the server received the request but answered {@code ERROR;code;text}.
 * <p>
 * It keeps the {@link ErrorCode}, so a controller can react to a specific case
 * (for example ACCOUNT_PENDING), and its message is the server's text, ready to show in a dialog.
 * The connection itself is still fine; if the connection is lost, {@link ServerConnectionException} is thrown instead.
 */
public class RequestRejectedException extends TelemedicineException {

    private static final long serialVersionUID = 1L;

    private final ErrorCode errorCode;

    /**
     * @param errorCode the code sent by the server
     * @param message   the text sent by the server, meant for the user
     */
    public RequestRejectedException(ErrorCode errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    public ErrorCode getErrorCode() {
        return errorCode;
    }
}
