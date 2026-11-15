package org.tourette.common.exceptions;

import org.junit.jupiter.api.Test;
import org.tourette.common.protocol.ErrorCode;
import java.io.IOException;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Unit tests of the custom exceptions.
 * Never delete tests
 */
class ExceptionsTest {

    @Test
    void invalidInputKeepsTheFieldNameAndBuildsTheMessage() {
        InvalidInputException e = new InvalidInputException("ticSeverity", "must be between 1 and 5");

        assertEquals("ticSeverity", e.getFieldName());
        assertEquals("ticSeverity: must be between 1 and 5", e.getMessage());
    }

    @Test
    void userAlreadyExistsKeepsTheUsername() {
        UserAlreadyExistsException e = new UserAlreadyExistsException("ana");

        assertEquals("ana", e.getUsername());
        assertEquals("The username 'ana' is already taken", e.getMessage());
    }

    @Test
    void notFoundBuildsTheMessageFromTypeAndId() {
        NotFoundException e = new NotFoundException("Patient", 7);

        assertEquals("Patient with id 7 not found", e.getMessage());
    }

    @Test
    void wrappingExceptionsKeepTheOriginalCause() {
        IOException original = new IOException("Connection reset");
        ServerConnectionException e = new ServerConnectionException("Lost connection to the server", original);

        // the original error is kept for debugging, the new message is for the user
        assertSame(original, e.getCause());
        assertEquals("Lost connection to the server", e.getMessage());
    }

    @Test
    void everyCustomExceptionIsATelemedicineException() {
        // Lets the GUI catch "any of our exceptions" with a single catch block
        assertInstanceOf(TelemedicineException.class, new AuthenticationException("Wrong username or password"));
        assertInstanceOf(TelemedicineException.class, new InvalidMessageException("Unknown command"));
        assertInstanceOf(TelemedicineException.class, new StorageException("Database not available"));
        assertInstanceOf(TelemedicineException.class, new RecordingException("Already recording"));
        assertInstanceOf(TelemedicineException.class, new BitalinoConnectionException("BITalino not found"));
        assertInstanceOf(TelemedicineException.class, new PermissionDeniedException("Only a patient can do this"));
        assertInstanceOf(TelemedicineException.class, new RequestRejectedException(ErrorCode.AUTH_FAILED, "Wrong password"));
    }

    @Test
    void requestRejectedKeepsTheServerCodeAndText() {
        RequestRejectedException e = new RequestRejectedException(ErrorCode.ACCOUNT_PENDING, "Waiting for approval");

        assertEquals(ErrorCode.ACCOUNT_PENDING, e.getErrorCode());
        assertEquals("Waiting for approval", e.getMessage());
    }

    @Test
    void notFoundCanAlsoTakeAFullMessage() {
        assertEquals("You have not chosen a doctor yet", new NotFoundException("You have not chosen a doctor yet").getMessage());
    }

    @Test
    void aMethodCanThrowAndTheCallerCatchesIt() {
        // Example of how the rest of the code will use them
        assertThrows(InvalidInputException.class, () -> validateSeverity(7));
    }

    /** Small helper that behaves like the real form validation will do */
    private static void validateSeverity(int severity) throws InvalidInputException {
        if (severity < 1 || severity > 5) {
            throw new InvalidInputException("ticSeverity", "must be between 1 and 5");
        }
    }
}
