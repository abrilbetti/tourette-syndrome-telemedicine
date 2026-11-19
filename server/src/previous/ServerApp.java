//package org.tourette.server;
//
//import org.tourette.common.exceptions.StorageException;
//import org.tourette.server.serverJDBC.ConnectionManagerJDBC;
//
//import java.io.IOException;
//import java.nio.file.Path;
//
///**
// * Entry point of the hospital server application.
// * <p>
// * Usage: run it from IntelliJ, or {@code java -jar server.jar [port]}.
// * Without arguments it listens on port 9000 (a registered port, above 1023,
// * as recommended in Topic 4 of the course). The database is the file {@code data/tourette.db},
// * created automatically the first time.
// */
//public class ServerApp {
//
//    /** Port used when none is given on the command line */
//    public static final int DEFAULT_PORT = 9000;
//
//    /** Database file, relative to the folder the server is started from */
//    public static final Path DATABASE_FILE = Path.of("server", "data", "tourette.db");
//
//    public static void main(String[] args) {
//        int port = DEFAULT_PORT;
//        if (args.length > 0) {
//            try {
//                port = Integer.parseInt(args[0]);
//            } catch (NumberFormatException e) {
//                System.err.println("Invalid port '" + args[0] + "', using " + DEFAULT_PORT);
//            }
//        }
//
//        // Build the layers from the bottom up: database -> DAOs -> services -> server
//        ServerServices services;
//        try {
//            //Database database = new Database(DATABASE_FILE);
//            ConnectionManagerJDBC database = new ConnectionManagerJDBC(DATABASE_FILE);
//
//            services = ServerServices.create(database);
//            System.out.println("Database ready: " + DATABASE_FILE.toAbsolutePath());
//        } catch (StorageException e) {
//            System.err.println("The server cannot start without its database: " + e.getMessage());
//            return;
//        }
//
//        TelemedicineServer server = new TelemedicineServer(port, services);
//
//        try {
//            server.start();
//        } catch (IOException e) {
//            // Typical cause: the port is already used by another program (BindException)
//            System.err.println("The server could not start on port " + port + ": " + e.getMessage());
//        }
//        // The accept loop runs in its own thread, so main() can end here while the server keeps working.
//        // Phase 8 will add here the admin console that stops the server with a password.
//    }
//}
