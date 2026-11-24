package patient.infrastructure.network;

import java.io.*;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

/**
 * Manages the TCP connection between the patient application and the hospital server.
 */
// NOTE: we implement Autocloseable so that PatientServerConnection can be within a try-with-resources, which
//implies that the closing of resources will be done automatically
public class PatientServerConnection implements AutoCloseable{
    // Server configuration
    private final String serverIPAddress;
    private final int serverPortNumber;

    // TCP communication resources -> one TCP socket with a reader and writer attached to its input and output streams
    private Socket socket; // establishes and maintains the TCP connection with the server
    private BufferedReader bufferedReader; // reads incoming JSON text messages received through the socket
    private BufferedWriter bufferedWriter; // writes (sends) outgoing JSON text messages through the socket

    /**
     * Constructor to enable connection to the hospital server.
     * @param serverIPAddress identifies the computer running the server
     * @param serverPortNumber TCP port on which the hospital server listens
     */
    public PatientServerConnection(String serverIPAddress, int serverPortNumber) {
        this.serverIPAddress = serverIPAddress;
        this.serverPortNumber = serverPortNumber;
    }

    /**
     * Establishes a TCP connection and defines the protocol for network communication.
     * This method must be called before performing any message sending or receiving.
     * @throws IOException
     */
    public void connect() throws IOException{
        // Guard clauses
        if(socket !=null && !socket.isClosed()){
            throw new IllegalStateException("Already connected to the hospital server");
        }

        // NOTE: we don't initialize the socket, buffered reader and buffered writer within a "try-with-resources" block, as this
        //would cause Java to automatically close them when the block finishes. Our goal is to maintain a persistent
        //connection so that PatientController can reuse it

        // Initialize the TCP socket
        socket = new Socket(serverIPAddress, serverPortNumber); // throws IOException
        try{
            // NOTE: because our protocol is text-based and TCP can only transport bytes, we wrap the input stream and output stream provided by the TCP socket
            //using readers and writers with UTF-8 (standard character encoding/decoding system used to convert text into bytes and vice versa), so that our messages
            //can be transmitted through TCP sockets

            // Initialize the input stream
            bufferedReader = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8)); // getInputStream() throws IOException

            // Initialize the output stream
            bufferedWriter = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8)); // getOutputStream() throws IOException
        } catch(IOException ioe){ // If initialization fails, we close the local socket and propagate the original exception
            try{
                this.close(); // throws IOException
                // NOTE: we call our own close() method instead of doing socket.close() because our method not only closes
                //the socket but also resets the object's attributes to ensure the object doesn't retain references to
                //partially initialized resources after a failure
            } catch (IOException closeError) {
                ioe.addSuppressed(closeError); // since we have two IOExceptions, addSuppressed() attaches "closeError" to
                //the original exception "ioe" as additional diagnostic information. If we don't do this, the original exception would be lost
            }
            throw ioe; // or ioe + closeError if an error when closing occurred
        }
    }

    /**
     * Method used to determine if the connection was properly established or not.
     * @return true if the connection exists or false otherwise.
     */
    public boolean isConnected() {
        return socket != null && socket.isConnected() && !socket.isClosed();
    }

    /**
     * Sends a JSON text message to the hospital server according to the established newline-delimited JSON protocol.
     * This method doesn't serialize Java objects into JSON. It expects the caller to provide an already serialized JSON string.
     * @param message already serialized JSON string to send
     * @throws IOException if communication fails
     */
    public void sendTextMessage(String message) throws IOException{
        // Guard clauses
        if(socket == null || socket.isClosed() || !socket.isConnected()){ // Ensure that this.connect() has been called before this.sendTextMessage()
            throw new IllegalStateException("Connection is not available. Not connected to the hospital server");
        }
        if(message == null || message.isBlank() || message.contains("\n") || message.contains("\r")){ // Validate the message framing
            // NOTE: checking if the message contains "\n" or "\r" is crucial because bufferedReader.readLine() stops reading when it finds those characters
            throw new IllegalArgumentException("Message must be non-empty and contain no line brakes");
        }

        // Send JSON text
        bufferedWriter.write(message); // writes the message to the socket's output stream
        bufferedWriter.write('\n'); // adds the delimiter indicating the end of the message according to our message framing design
        bufferedWriter.flush(); // flushes the stream

    }

    /**
     * Receives a JSON text message from the hospital server.
     * This method does not deserialize JSON messages into Java objects. Instead, it decodes the bytes from the input
     * stream and reconstructs the JSON text according to the established protocol.
     * @return the received JSON text message
     * @throws IOException if communication fails
     */
    public String receiveTextMessage() throws IOException{
        // Guard clause
        if(socket == null || socket.isClosed() || !socket.isConnected()){ // Ensure that this.connect() has been called before this.sendTextMessage()
            throw new IllegalStateException("Connection is not available. Not connected to the hospital server");
        }

        // Read one complete message
        String responseFromServer = bufferedReader.readLine(); // returns a String containing the contents of the line,
        //not including any line-termination characters (such as "\n"), or null if the end of the stream has been reached
        //without reading any characters

        // Check if the server closed the connection
        if(responseFromServer == null){
            throw new EOFException("The hospital server closed the connection"); // signals that an end of file or end
            //of stream has been reached unexpectedly during input
        }
        return responseFromServer;
    }

    /**
     * Closes the TCP connection and release its resources.
     * @throws IOException if closing the socket fails
     */
    @Override
    public void close() throws IOException {
        // Close connection (release network resources)
        try{
            if(socket != null){
                socket.close(); // closing the socket also closes its associated input and output streams
                // NOTE: Once a socket has been closed, it is not available for further networking use
                //(i.e. can't be reconnected or rebound). A new socket needs to be created
            }
        } finally { // Ensure the object attributes are reset even if close() throws an IOException
            socket = null;
            bufferedReader = null;
            bufferedWriter = null;
        }
    }
}
