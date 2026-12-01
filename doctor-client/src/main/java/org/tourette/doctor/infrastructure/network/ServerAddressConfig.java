package org.tourette.doctor.infrastructure.network;
import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * Address (host and port) of the hospital server, read from the text file "tictrack.properties".
 * <p>
 * WHY A FILE: the server can run on any computer of the team, and every computer has a different IP address. With
 * this file, each person writes the address ONCE on his/her own computer, and nobody has to search for "localhost"
 * in the code, change it and rebuild. The file is NOT uploaded to GitHub (it is in .gitignore): every computer keeps
 * its own copy. The repository only has the template "tictrack.properties.example".
 *
 * server.host=192.168.1.20
 * server.port=9000
 *
 * WHERE: in the folder from which the application is started. In IntelliJ that is the project folder (the folder
 * with the main pom.xml). If it is not there, the parent folder is also checked (in case the application is started
 * from the module folder).
 *
 * IF THERE IS NO FILE, or a value is wrong, the application does not stop: it uses "localhost" and port 9000 (the
 * server on the same computer), so the project still works "out of the box", and it prints a warning in the console.
 *
 * The same class exists in the patient application, both applications read the same file.
 */
public final class ServerAddressConfig {

    /** Name of the configuration file */
    public static final String FILE_NAME = "tictrack.properties";

    /** Values used when there is no file or a value is wrong: the server on this same computer */
    public static final String DEFAULT_HOST = "localhost";
    public static final int DEFAULT_PORT = 9000;

    // Keys of the file
    static final String HOST_KEY = "server.host";
    static final String PORT_KEY = "server.port";

    private final String host;
    private final int port;
    private final String source; // where the values come from (shown in the console)

    private ServerAddressConfig(String host, int port, String source) {
        this.host = host;
        this.port = port;
        this.source = source;
    }

    /**
     * Reads tictrack.properties from the folder where the application was started (or from its parent folder).
     * It never throws an exception: if something is wrong, it uses the default values and prints a warning.
     * @return the address of the hospital server
     */
    public static ServerAddressConfig load() {
        Path inWorkingFolder = Path.of(FILE_NAME).toAbsolutePath();
        if (Files.isRegularFile(inWorkingFolder)) {
            return load(inWorkingFolder);
        }
        Path parent = inWorkingFolder.getParent().getParent(); // the folder above the working folder
        if (parent != null && Files.isRegularFile(parent.resolve(FILE_NAME))) {
            return load(parent.resolve(FILE_NAME));
        }
        System.out.println("TicTrack: " + FILE_NAME + " not found in " + inWorkingFolder.getParent()
                + " -> using the server on this computer (" + DEFAULT_HOST + ":" + DEFAULT_PORT + ")");
        return new ServerAddressConfig(DEFAULT_HOST, DEFAULT_PORT, "default values");
    }

    /**
     * Reads one configuration file. Package-private so the unit tests can use a temporary file.
     * @param file path of the .properties file
     * @return the address of the hospital server (default values for the missing or wrong ones)
     */
    static ServerAddressConfig load(Path file) {
        Properties properties = new Properties();
        try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            properties.load(reader); // Java reads the "key=value" lines and ignores the comments (#)
        } catch (IOException | IllegalArgumentException e) {
            System.err.println("TicTrack: " + file + " cannot be read (" + e.getMessage() + ") -> using "
                    + DEFAULT_HOST + ":" + DEFAULT_PORT);
            return new ServerAddressConfig(DEFAULT_HOST, DEFAULT_PORT, "default values");
        }

        // Host: any IP address or computer name, without spaces
        String host = properties.getProperty(HOST_KEY, DEFAULT_HOST).trim();
        if (host.isEmpty() || host.contains(" ")) {
            System.err.println("TicTrack: " + HOST_KEY + " in " + file + " is not valid (\"" + host + "\") -> using "
                    + DEFAULT_HOST);
            host = DEFAULT_HOST;
        }

        // Port: a number between 1 and 65535
        int port = DEFAULT_PORT;
        String portText = properties.getProperty(PORT_KEY);
        if (portText != null && !portText.isBlank()) {
            try {
                port = Integer.parseInt(portText.trim());
                if (port < 1 || port > 65535) {
                    throw new NumberFormatException("out of range");
                }
            } catch (NumberFormatException e) {
                System.err.println("TicTrack: " + PORT_KEY + " in " + file + " must be a number between 1 and 65535 (\""
                        + portText.trim() + "\") -> using " + DEFAULT_PORT);
                port = DEFAULT_PORT;
            }
        }

        System.out.println("TicTrack: hospital server = " + host + ":" + port + " (from " + file + ")");
        return new ServerAddressConfig(host, port, file.toString());
    }

    /** @return IP address or name of the server computer, for example "192.168.1.20" or "localhost" */
    public String getHost() {
        return host;
    }

    /** @return port of the server, normally 9000 */
    public int getPort() {
        return port;
    }

    /** @return "default values" or the path of the file that was read */
    public String getSource() {
        return source;
    }

    /** @return "host" if the port is the default one, otherwise "host:port" (the format of the doctor login screen) */
    public String toAddressText() {
        return port == DEFAULT_PORT ? host : host + ":" + port;
    }

    @Override
    public String toString() {
        return host + ":" + port;
    }
}
