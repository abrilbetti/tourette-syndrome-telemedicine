package org.tourette.common.protocol;

import org.tourette.common.exceptions.InvalidMessageException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * One message of our protocol: a {@link Command} plus a list of text fields.
 * <p>
 * On the network a message is ONE line: {@code COMMAND;field1;field2;...}
 * (newline-delimited framing, as in Topic 4 of the course). Because a field may contain
 * the separator or a line break (for example the free-text notes of the symptom form),
 * those characters are "escaped" with a backslash when the line is built and restored when it is read:
 * <ul>
 *   <li>{@code \} is written as {@code \\}</li>
 *   <li>{@code ;} is written as {@code \;}</li>
 *   <li>a line break is written as {@code \n} (and a carriage return as {@code \r})</li>
 * </ul>
 * Both client and server use this class, so they can never disagree on the format.
 */
public final class Message {

    /** Character that separates the command and the fields */
    public static final char SEPARATOR = ';';
    private static final char ESCAPE = '\\';

    private final Command command;
    private final List<String> fields;

    /**
     * @param command the action of this message
     * @param fields  zero or more text fields, in the order the protocol defines for that command
     */
    public Message(Command command, String... fields) {
        if (command == null) {
            throw new IllegalArgumentException("The command of a message cannot be null");
        }
        this.command = command;
        List<String> copy = new ArrayList<>();
        for (String field : fields) {
            // A null field travels as an empty text, so the receiver never gets "null"
            copy.add(field == null ? "" : field);
        }
        this.fields = Collections.unmodifiableList(copy);
    }

    public Command getCommand() {
        return command;
    }

    /** @return all the fields, read-only */
    public List<String> getFields() {
        return fields;
    }

    public int getFieldCount() {
        return fields.size();
    }

    /**
     * @param index position of the field, starting at 0 (the command is not counted)
     * @return the field as text
     * @throws InvalidMessageException if the message does not have that many fields
     */
    public String getField(int index) throws InvalidMessageException {
        if (index < 0 || index >= fields.size()) {
            throw new InvalidMessageException(command + " needs field " + (index + 1)
                    + " but only " + fields.size() + " field(s) were received");
        }
        return fields.get(index);
    }

    /**
     * Reads a field that must be an integer, for example: an id or a sampling rate.
     *
     * @param index position of the field, starting at 0
     * @return the field converted to int
     * @throws InvalidMessageException if the field is missing or is not a whole number
     */
    public int getIntField(int index) throws InvalidMessageException {
        String value = getField(index);
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            throw new InvalidMessageException(command + ": field " + (index + 1)
                    + " must be a whole number but was '" + value + "'", e);
        }
    }

    /**
     * Builds the text line that is sent through the socket (without the final line break,
     * which PrintWriter.println() adds).
     *
     * @return for example: "LOGIN;ana;secret123"
     */
    public String toLine() {
        StringBuilder line = new StringBuilder(command.name());
        for (String field : fields) {
            line.append(SEPARATOR).append(escape(field));
        }
        return line.toString();
    }

    /**
     * Reads a line received from the socket and rebuilds the message.
     *
     * @param line the text read with BufferedReader.readLine()
     * @return the message with its command and its (unescaped) fields
     * @throws InvalidMessageException if the line is empty, the command is unknown or an escape is wrong
     */
    public static Message parse(String line) throws InvalidMessageException {
        if (line == null || line.isBlank()) {
            throw new InvalidMessageException("Empty message received");
        }
        List<String> parts = split(line);
        Command command = Command.fromName(parts.get(0).trim());
        String[] fields = parts.subList(1, parts.size()).toArray(new String[0]);
        return new Message(command, fields);
    }

    /** Replaces the special characters of one field by their escaped form. */
    private static String escape(String field) {
        StringBuilder escaped = new StringBuilder();
        for (char c : field.toCharArray()) {
            switch (c) {
                case ESCAPE -> escaped.append(ESCAPE).append(ESCAPE);
                case SEPARATOR -> escaped.append(ESCAPE).append(SEPARATOR);
                case '\n' -> escaped.append(ESCAPE).append('n');
                case '\r' -> escaped.append(ESCAPE).append('r');
                default -> escaped.append(c);
            }
        }
        return escaped.toString();
    }

    /** Splits a line at the separators that are NOT escaped, restoring the escaped characters. */
    private static List<String> split(String line) throws InvalidMessageException {
        List<String> parts = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == ESCAPE) {
                if (i + 1 >= line.length()) {
                    throw new InvalidMessageException("The message ends with an incomplete escape '\\'");
                }
                char next = line.charAt(++i);
                switch (next) {
                    case ESCAPE -> current.append(ESCAPE);
                    case SEPARATOR -> current.append(SEPARATOR);
                    case 'n' -> current.append('\n');
                    case 'r' -> current.append('\r');
                    default -> throw new InvalidMessageException("Unknown escape '\\" + next + "' in the message");
                }
            } else if (c == SEPARATOR) {
                parts.add(current.toString());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }
        parts.add(current.toString());
        return parts;
    }

    @Override
    public String toString() {
        return toLine();
    }
}
