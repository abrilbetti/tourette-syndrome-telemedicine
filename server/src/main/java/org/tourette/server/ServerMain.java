package org.tourette.server;

import org.tourette.common.exceptions.StorageException;
import org.tourette.server.db.Database;
import org.tourette.server.db.UserDataAccessObject;
import org.tourette.server.db.UserDataAccessObject;
import org.tourette.server.security.AuthenticationService;

import java.io.IOException;
import java.nio.file.Path;

/**
 * Entry point of the hospital server application.
 * <p>
 * Usage: run it from IntelliJ, or {@code java -jar server.jar [port]}.
 * Without arguments it listens on port 9000 (a registered port, above 1023,
 * as recommended in Topic 4 of the course). The database is the file {@code data/tourette.db},
 * created automatically the first time.
 */
public class ServerMain {

    /** Port used when none is given on the command line */
    public static final int DEFAULT_PORT = 9000;

    /** Database file, relative to the folder the server is started from */
    public static final Path DATABASE_FILE = Path.of("data", "tourette.db");

    public static void main(String[] args) {
        int port = DEFAULT_PORT;
        if (args.length > 0) {
            try {
                port = Integer.parseInt(args[0]);
            } catch (NumberFormatException e) {
                System.err.println("Invalid port '" + args[0] + "', using " + DEFAULT_PORT);
            }
        }

        // Build the layers from the bottom up: database -> DAO -> service -> server
        AuthenticationService authenticationService;
        try {
            Database database = new Database(DATABASE_FILE);
            authenticationService = new AuthenticationService(new UserDataAccessObject(database));
            System.out.println("Database ready: " + DATABASE_FILE.toAbsolutePath());
        } catch (StorageException e) {
            System.err.println("The server cannot start without its database: " + e.getMessage());
            return;
        }

        TelemedicineServer server = new TelemedicineServer(port, authenticationService);
        try {
            server.start();
        } catch (IOException e) {
            // Typical cause: the port is already used by another program (BindException)
            System.err.println("The server could not start on port " + port + ": " + e.getMessage());
        }
        // The accept loop runs in its own thread, so main() can end here while the server keeps working.
        // Phase 8 will add here the admin console that stops the server with a password.
    }
}
