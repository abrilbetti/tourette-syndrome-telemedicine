package patient.service;

import patient.infrastructure.network.PatientServerConnection;

import java.util.List;
import java.util.Objects;

/**
 * Manages background network operations between the patient application and the hospital server.
 */
public class NetworkService {
    private final PatientServerConnection connection; // persistent TCP connection
    private NetworkTask networkTask;
    private Thread networkThread;

    // This class owns a single PatientServerConnection instance and ensures that only one network operation uses it at a time
    // It coordinates
    /*
    * NOTE:
    * This class can maintain a reference to the same PatientServerConnection throughout the patient session,
    * ensuring that only one network operation uses it at a time.
    * This is very important as our protocol requires the patient to submit the questionnaire, receive confirmation and
    * later upload the physiological recording over the same persistent connection.
    * It coordinates the life cycle of sending and receiving messages, ensuring that requests sharing the same TCP connection do not overlap.
    * */

    /**
     * Constructor that receives a connection to the server.
     * @param connection persistent TCP connection between the patient and server
     */
    public NetworkService(PatientServerConnection connection) {
        this.connection = Objects.requireNonNull(connection);
    }

    /**
     * Submits the patient's signs and symptoms questionnaire in a background thread.
     * @param message serialized JSON of the signs and symptoms questionnaire
     * @return the network task
     */
    public NetworkTask submitSingleMessage(String message){
       // Guard clause to prevent the overlapping of network operations
        if(networkThread !=null && networkThread.isAlive()){
            throw new IllegalStateException("A network operation is already running");
        }

        networkTask = new NetworkTask(connection, List.of(message));
        networkThread = new Thread(networkTask);
        networkThread.start();

        return networkTask;
    }

    /**
     * Submits the physiological signal recording in blocks.
     * @param messages serialized JSON recording blocks
     * @return the network task
     */
    public NetworkTask submitListOfMessages(List<String> messages){
        // Guard clause to prevent the overlapping of network operations
        if(networkThread !=null && networkThread.isAlive()){
            throw new IllegalStateException("A network operation is already running");
        }

        networkTask = new NetworkTask(connection, messages);
        networkThread = new Thread(networkTask);
        networkThread.start();

        return networkTask;
    }

    /**
     * Method to check whether the network thread is alive or not.
     * @return true if the thread is functioning or false otherwise.
     */
    public boolean isNetworkThreadAlive(){
        // TODO NOTE: this method is only for testing purposes in NetworkServiceTest
        return networkThread != null && networkThread.isAlive();
    }

}
