package server.network;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * Writes the activity of the server in the console with the time in front, for example:
 * {@code [10:15:02] Client 1 connected from /127.0.0.1:53211}.
 * The server has several threads (one per client), and println() is synchronized, so the lines never mix.
 * Passwords and signal values are never written here.
 */
public final class ServerLog {

    // Always hh:mm:ss (LocalTime.toString() would write "12:01" when the seconds are 0)
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss");

    private ServerLog() {
        // Utility class: only static methods
    }

    /** Normal activity: clients connecting, requests answered... */
    public static void info(String message) {
        System.out.println("[" + LocalTime.now().format(TIME) + "] " + message);
    }

    public static void error(String message) {
        System.err.println("[" + LocalTime.now().format(TIME) + "] " + message);
    }
}
