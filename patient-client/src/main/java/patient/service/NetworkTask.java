package patient.service;

import patient.infrastructure.network.PatientServerConnection;

import java.io.IOException;
import java.util.List;
import java.util.Objects;

/**
 * This class runs in a background thread, since it executes blocking network operations with the hospital server that could
 * freeze the application interface.
 * Sends one or more JSON messages belonging to the same submission and waits for a single server response.
 */
public class NetworkTask implements Runnable{
    private final PatientServerConnection connection; // references the persistent TCP connection
    private final List<String> messages; // list containing all serialized JSON messages belonging to a submission
    private volatile boolean isFinished = false; // indicates whether the background operation has finished. It is visible for the rest of the threads
    private String responseFromServer; // stores the JSON response from the server
    private Exception error; // stores any exception occurring during communication

    /**
     * Constructor for a network submission task.
     * @param connection persistent TCP connection to the server
     * @param messages serialized JSON messages to send
     */
    public NetworkTask(PatientServerConnection connection, List<String> messages) {
        // Guard clauses
        this.connection = Objects.requireNonNull(connection);
        if(messages == null || messages.isEmpty()){
            throw new IllegalArgumentException("At least one message is required");
        }
        this.messages = messages;
    }


    @Override
    public void run() {
        try{
            // Send all JSON messages belonging to the submission
            for(String message: messages){
                connection.sendTextMessage(message);
            }
            // Wait for the server's response
            responseFromServer = connection.receiveTextMessage();

        } catch (IOException e) { // the connection may have failed. Therefore, we close it
            error = e;
            try{
                connection.close();
            } catch(IOException closeError){
                e.addSuppressed(closeError); // since we have two IOExceptions, addSuppressed() attaches "closeError" to
                //the original exception "e" as additional diagnostic information. If we don't do this, the original exception would be lost
            }
        } finally{
            isFinished = true;
            // We check if the thread has finished its execution or not.
        }
    }

    public boolean isFinished() {
        return isFinished;
    }

    public String getResponseFromServer() {
        return responseFromServer;
    }

    public Exception getError() {
        return error;
    }
}
