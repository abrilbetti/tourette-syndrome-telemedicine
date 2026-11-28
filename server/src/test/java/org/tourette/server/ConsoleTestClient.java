package org.tourette.server;

import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.TrustManagerFactory;
import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.KeyStore;
import java.util.Scanner;

/**
 * Small manual tool to talk to the hospital server by hand, through TLS 1.3 like the real applications
 * (it is in the test folder, so it is not part of the delivered application).
 * Start the server first, then run this class and type one JSON request per line, for example:
 * {@code {"type":"REQUEST","action":"LOGIN","data":{"username":"ana","password":"Tics2026!"}}}
 * Type EXIT to quit.
 * <p>
 * Optional arguments: host and port, for example: {@code 192.168.1.20 9000} to test from another computer.
 */
public class ConsoleTestClient {

    private static final int DEFAULT_PORT = 9000;

    // Trust file with the TicTrack server certificate (copy in server/src/test/resources/tls)
    private static final String TRUSTSTORE_RESOURCE = "/tls/client-truststore.p12";
    private static final String TRUSTSTORE_PASSWORD = "TicTrackTLS2026";

    public static void main(String[] args) {
        String host = args.length > 0 ? args[0] : "localhost";
        int port = args.length > 1 ? Integer.parseInt(args[1]) : DEFAULT_PORT;

        try (SSLSocket socket = openTlsSocket(host, port);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
             PrintWriter out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
             Scanner keyboard = new Scanner(System.in)) {

            System.out.println("Connected to " + host + ":" + port + " with " + socket.getSession().getProtocol()
                    + " (" + socket.getSession().getCipherSuite() + "). Type a JSON line (EXIT to quit):");
            while (true) {
                System.out.print("> ");
                if (!keyboard.hasNextLine()) {
                    break;
                }
                String line = keyboard.nextLine();
                if (line.equalsIgnoreCase("EXIT")) {
                    break;
                }
                out.println(line);
                String answer = in.readLine();
                if (answer == null) {
                    System.out.println("The server closed the connection.");
                    break;
                }
                System.out.println("< " + answer);
            }
        } catch (IOException | GeneralSecurityException e) {
            System.err.println("Could not talk to the server at " + host + ":" + port + ": " + e.getMessage());
        }
    }

    /**
     * Opens a TLS 1.3 connection that trusts only the TicTrack server certificate, like the patient application.
     * @param host IP address or name of the server computer
     * @param port TCP port of the server
     * @return a connected SSLSocket whose handshake has already finished
     * @throws IOException if the server cannot be reached or its certificate is not the TicTrack one
     * @throws GeneralSecurityException if the trust file cannot be used
     */
    private static SSLSocket openTlsSocket(String host, int port) throws IOException, GeneralSecurityException {
        KeyStore trustStore = KeyStore.getInstance("PKCS12");
        try (InputStream trustFile = ConsoleTestClient.class.getResourceAsStream(TRUSTSTORE_RESOURCE)) {
            if (trustFile == null) {
                throw new FileNotFoundException("Missing " + TRUSTSTORE_RESOURCE + " in server/src/test/resources");
            }
            trustStore.load(trustFile, TRUSTSTORE_PASSWORD.toCharArray());
        }
        TrustManagerFactory trustManagerFactory = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
        trustManagerFactory.init(trustStore);

        SSLContext context = SSLContext.getInstance("TLSv1.3");
        context.init(null, trustManagerFactory.getTrustManagers(), null);

        SSLSocket socket = (SSLSocket) context.getSocketFactory().createSocket(host, port);
        socket.setEnabledProtocols(new String[]{"TLSv1.3"});
        socket.startHandshake(); // checks the server certificate now, before anything is typed
        return socket;
    }
}
