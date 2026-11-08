package org.tourette.server;

import java.io.IOException;

/**
 * Entry point of the hospital server application.
 * <p>
 * Usage: run it from IntelliJ, or {@code java -jar server.jar [port]}.
 * Without arguments it listens on port 9000 (a registered port, above 1023,
 * recommended in Topic 4 of the course)
 */
public class ServerMain {

    /** Port used when none is given on the command line */
    public static final int DEFAULT_PORT = 9000;

    public static void main(String[] args) {
        int port = DEFAULT_PORT;
        if (args.length > 0) {
            try {
                port = Integer.parseInt(args[0]);
            } catch (NumberFormatException e) {
                System.err.println("Invalid port '" + args[0] + "', using " + DEFAULT_PORT);
            }
        }

        TelemedicineServer server = new TelemedicineServer(port);
        try {
            server.start();
        } catch (IOException e) {
            // Typical cause: the port is already used by another program (BindException)
            System.err.println("The server could not start on port " + port + ": " + e.getMessage());
        }
        // The accept loop runs in its own thread, so main() can end here while the server keeps working.
        //TODO
        // Phase 8 will add here the admin console that stops the server with a password.
    }
}
