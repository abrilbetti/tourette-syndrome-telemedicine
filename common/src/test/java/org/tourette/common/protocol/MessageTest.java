package org.tourette.common.protocol;

import org.junit.jupiter.api.Test;
import org.tourette.common.exceptions.InvalidMessageException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Unit tests of the protocol format (Command + Message).
 * Never delete tests
 */
class MessageTest {

    @Test
    void buildsTheLineWithCommandAndFields() {
        Message message = new Message(Command.LOGIN, "ana", "secret123");

        assertEquals("LOGIN;ana;secret123", message.toLine());
    }

    @Test
    void parsesALineBackIntoCommandAndFields() throws InvalidMessageException {
        Message message = Message.parse("LOGIN;ana;secret123");

        assertEquals(Command.LOGIN, message.getCommand());
        assertEquals(2, message.getFieldCount());
        assertEquals("ana", message.getField(0));
        assertEquals("secret123", message.getField(1));
    }

    @Test
    void commandWithoutFieldsWorks() throws InvalidMessageException {
        assertEquals("LOGOUT", new Message(Command.LOGOUT).toLine());
        assertEquals(0, Message.parse("LOGOUT").getFieldCount());
    }

    @Test
    void separatorsAndLineBreaksInsideAFieldSurviveTheTrip() throws InvalidMessageException {
        // Free-text notes can contain ';', '\' and line breaks
        String notes = "Tics worse at night; tired\nC:\\folder";
        Message original = new Message(Command.ADD_NOTE, "7", notes);

        String line = original.toLine();
        Message received = Message.parse(line);

        // The line itself has no real line break, so readLine() reads it in one piece
        assertEquals(-1, line.indexOf('\n'));
        assertEquals(notes, received.getField(1));
    }

    @Test
    void emptyFieldsAreKept() throws InvalidMessageException {
        Message received = Message.parse(new Message(Command.REGISTER_PATIENT, "ana", "", "Ana").toLine());
        assertEquals(3, received.getFieldCount());
        assertEquals("", received.getField(1));
    }

    @Test
    void readsIntegerFields() throws InvalidMessageException {
        assertEquals(1000, Message.parse("START_RECORDING;1000;2").getIntField(0));
    }

    @Test
    void unknownCommandIsRejected() {
        assertThrows(InvalidMessageException.class, () -> Message.parse("HACK;everything"));
    }

    @Test
    void emptyLineIsRejected() {
        assertThrows(InvalidMessageException.class, () -> Message.parse(""));
        assertThrows(InvalidMessageException.class, () -> Message.parse(null));
    }

    @Test
    void missingFieldIsRejected() throws InvalidMessageException {
        Message message = Message.parse("LOGIN;ana");

        assertThrows(InvalidMessageException.class, () -> message.getField(1));
    }

    @Test
    void nonNumericIntegerFieldIsRejected() throws InvalidMessageException {
        Message message = Message.parse("START_RECORDING;fast;2");

        assertThrows(InvalidMessageException.class, () -> message.getIntField(0));
    }

    @Test
    void errorAnswerCarriesCodeAndMessage() throws InvalidMessageException {
        Message error = new Message(Command.ERROR, ErrorCode.AUTH_FAILED.name(), "Wrong username or password");
        Message received = Message.parse(error.toLine());

        assertEquals(Command.ERROR, received.getCommand());
        assertEquals(ErrorCode.AUTH_FAILED, ErrorCode.valueOf(received.getField(0)));
        assertEquals("Wrong username or password", received.getField(1));
    }
}