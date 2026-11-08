package org.tourette.server;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

/**
 * Small manual tool to talk to the server by hand
 * (it is in the test folder, so it is not part of the delivered application).
 * Run ServerMain first, then this class, and type
 * protocol lines such as {@code LOGIN;ana;1234} or {@code LOGOUT}. Type EXIT to quit.
 * <p>
 * Optional arguments: host and port, for example: {@code 192.168.1.20 9000} to test from another computer.
 */
public class ConsoleTestClient {

    public static void main(String[] args) {
        String host = args.length > 0 ? args[0] : "localhost";
        int port = args.length > 1 ? Integer.parseInt(args[1]) : ServerMain.DEFAULT_PORT;

        try (Socket socket = new Socket(host, port);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
             PrintWriter out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
             Scanner keyboard = new Scanner(System.in)) {

            System.out.println("Connected to " + host + ":" + port + ". Type a protocol line (EXIT to quit):");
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
        } catch (IOException e) {
            System.err.println("Could not talk to the server at " + host + ":" + port + ": " + e.getMessage());
        }
    }
}
