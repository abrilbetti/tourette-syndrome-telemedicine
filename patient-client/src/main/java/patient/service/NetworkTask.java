package patient.service;

import patient.infrastructure.network.PatientServerConnection;
import patient.infrastructure.protocol.PatientProtocol;
import patient.infrastructure.protocol.PatientProtocolException;

import java.io.IOException;
import java.util.List;
import java.util.Objects;

/**
 * This class runs in a background thread, since it executes blocking network operations with the hospital server that could
 * freeze the application interface.
 * Supports:
 * 1) Ordinary request-response operations (send-receive) and waits for a single server response.
 * 2) Monitoring submissions and waits for the server's individual responses per each block sent.
 */
public class NetworkTask implements Runnable{
    private final PatientServerConnection connection; // references the persistent TCP connection
    private final PatientProtocol patientProtocol; // JSON text-based protocol. It is final since the protocol never has to change
    //during the patient's session
    private final List<String> jsonMessages; // list containing all JSON messages belonging to a submission
    private volatile boolean isFinished = false; // indicates that the background operation has finished, whether it was
    //successfully or unsuccessfully. It is visible (volatile) for the rest of the threads (only the Swing thread in our application)
    private final boolean isSubmitMonitoringRequested;

    private volatile int confirmedBlocksCounter = 0; // number of monitoring blocks confirmed (OK) by the server. It is
    //volatile because the background thread writes it and the Swing thread reads it to show the progress bar
    private String rawResponseFromServer; // stores the JSON response from the server
    private Exception error; // stores any exception occurring during communication

    /**
     * Constructor for a single-request-single-response operation.
     * @param connection TCP connection to the server
     * @param jsonMessage JSON-format messages to send
     */
    public NetworkTask(PatientServerConnection connection, String jsonMessage) {
        // Guard clauses
        this.connection = Objects.requireNonNull(connection);
        if(jsonMessage == null || jsonMessage.isEmpty()){
            throw new IllegalArgumentException("At least one message is required");
        }
        this.patientProtocol = null;
        this.jsonMessages = List.of(jsonMessage);
        this.isSubmitMonitoringRequested = false;
    }

    /**
     * Constructor for a monitoring submission.
     * @param connection TCP connection to the server
     * @param patientProtocol JSON-text based protocol
     * @param jsonMessages JSON-format monitoring
     */
    public NetworkTask(PatientServerConnection connection, PatientProtocol patientProtocol, List<String> jsonMessages) {
        // Guard clauses
        this.connection = Objects.requireNonNull(connection);
        if(jsonMessages == null || jsonMessages.isEmpty()){
            throw new IllegalArgumentException("At least one message is required");
        }
        this.patientProtocol = Objects.requireNonNull(patientProtocol);
        this.jsonMessages = jsonMessages;
        this.isSubmitMonitoringRequested = true;
    }


    @Override
    public void run() {
        try{
            if(isSubmitMonitoringRequested){ // Monitoring submission
                for(String message: jsonMessages){ // iterate through all the monitoring blocks and send them individually
                    connection.sendTextMessage(message);
                    rawResponseFromServer = connection.receiveTextMessage();

                    int parsedResponseFromServer = patientProtocol.fromJsonMonitoring(rawResponseFromServer); // throws PatientProtocolException

                    if(parsedResponseFromServer != PatientProtocol.SUCCESSFUL_SUBMISSION){
                        return;
                    }

                    confirmedBlocksCounter++;
                }
            } else { // Single-request-single-response operation
                String jsonMessage = jsonMessages.get(0);
                connection.sendTextMessage(jsonMessage);
                rawResponseFromServer = connection.receiveTextMessage();
            }
        } catch (IOException | RuntimeException | PatientProtocolException e) { // the connection may have failed. Therefore, we close it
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

    public String getRawResponseFromServer() {
        // Guard clauses
        if(!isFinished){
            throw new IllegalStateException("The network operation has not finished");
        }
        if(error != null){
            throw new IllegalStateException("The network operation failed", error);
        }
        return rawResponseFromServer;
    }

    /**
     * @return number of monitoring blocks that the server has confirmed with OK until now (used for the progress bar)
     */
    public int getConfirmedBlocksCounter() {
        return confirmedBlocksCounter;
    }

    public Exception getError() {

        return error;
    }
}
