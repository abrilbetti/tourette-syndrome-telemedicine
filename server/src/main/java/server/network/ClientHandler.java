package server.network;

import java.io.*;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

/**
 * This class is responsible for one connected client socket over the lifetime of that connection. This class mirrors the text framing established
 * in PatientServerConnection within the "patient-client" project.
 */
public class ClientHandler implements Runnable{

    private final Socket socket;
    private final HospitalServer server;

    private BufferedReader reader;
    private BufferedWriter writer;

    /**
     * Constructor of ClientHandler that sets its fields.
     * @param socket Socket object that represents the client's socket.
     * @param server HospitalServer object that is in charge of handling this particular thread (this client connection).
     */
    public ClientHandler(Socket socket, HospitalServer server){
        this.socket = socket;
        this.server = server;
    }

    @Override
    public void run(){
        try{
            // We instantiate both BufferedReader and BufferedWriter
            reader = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
            writer = new BufferedWriter((new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8)));

            String incomingJson;
            while((incomingJson = reader.readLine()) != null){
                // TODO CHANGE THE responseJson set to null and initialise it calling the appropriate method (equivalent to PatientController) --> RequestDispatcher
                String responseJson = null; // = dispatcher.dispatch(incomingJson) --> call the method that generates the response
                sendMessage(responseJson);
            }
        } catch (IOException e){
            // TODO CHECK WHAT DO WE WANT TO DO: MAYBE BECAUSE THE CLIENT DISCONNECTED ABRUPTELY?
        } finally{
            // We use the reomove client method of HospitalServer and pass the current ClientHandler by parameter
            server.removeClient(this);
        }
    }

    /**
     * Method responsible for writing a received JSON message only if the writer is not null and the client's socket is open.
     * @param jsonMessage String variable that contains the JSON message.
     * @throws IOException if there is an unexpected event related to the use of the Writer object or if the message's frame is not the expected.
     */
    public synchronized void sendMessage(String jsonMessage) throws IOException{
        // Guard clauses
        if(writer == null || socket.isClosed()){
            throw new IOException("Client connection is closed.");
        }

        if(jsonMessage == null || jsonMessage.isBlank() || jsonMessage.contains("\n") || jsonMessage.contains("\r")){ // Validate the message framing
            // NOTE: checking if the message contains "\n" or "\r" is crucial because bufferedReader.readLine() stops reading when it finds those characters
            throw new IllegalArgumentException("Message must be non-empty and contain no line brakes");
            // TODO SHOULD THIS BE A PERSONALIZED EXCEPTION "change of protocol" or " unexpected protocol" or sth like this??
        }

        // Send JSON text
        writer.write(jsonMessage); // writes the message to the socket's output stream
        writer.write('\n'); // adds the delimiter indicating the end of the message according to our message framing design
        writer.flush(); // flushes the stream
    }

    /**
     * Method responsible for closing client connections to the server through sockets. This method is used in HospitalServer when we close
     * the server.
     */
    public void closeQuietly(){
        try{
            // We close the client's socket only if it is not null and if it is not closed
            if(socket != null && !socket.isClosed()){
                socket.close();
            }
        } catch(IOException e){
            // TODO
        }
    }
}