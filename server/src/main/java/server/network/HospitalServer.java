package server.network;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import server.service.security.TlsServerSocketFactory;

/**
 * This class is responsible for starting/stopping the ServerSocket, accepting concurrent client connections,
 * tracking active clients, and checking connected clients before shutting down.
 */
public class HospitalServer {
    // TODO DO NOT USE THE SAME PORT THAT I USED IN PatientServerConnectionTest. OTHERWISE, IT WOULD GIVE AN ERROR
    // TODO PORT 0 TELLS THE OPERATING SYSTEM TO ASSIGN AN AVAILABLE PORT AUTOMATICALLY

    private final int portNumber;
    private final List<ClientHandler> activeClients = new CopyOnWriteArrayList<>(); // list that contains all the ClientHandler objects that are active

    private ServerSocket serverSocket;
    private volatile boolean running = false; // variable to know if the server should keep accepting connections or shut down

    public HospitalServer(int port){
        this.portNumber = port;
    }

    /**
     * Method that waits and accepts new clients whenever the volatile running variable is true.
     * @throws IOException if there is an exception when creating the client's socket.
     */
    public void start() throws IOException {
        serverSocket = TlsServerSocketFactory.create(portNumber); // TLS 1.3 server socket (encrypted connections)
        running = true;

        while(running){
            try{
                Socket clientSocket = serverSocket.accept(); // we accept the new client
                ClientHandler handler = new ClientHandler(clientSocket, this); // we create a ClientHandler object out of the accepted client's socket
                activeClients.add(handler); // we add the ClientHandler object to out lit of active clients
            }catch(IOException e){
                if(running){ // if the volatile variable is true, we handle the accept error leaving the server connected
                    // log out or handle accept error while server is supposed to stay up
                }
            }
        }

    }

    /**
     * Method tht retrieves the amount of connected clients.
     * @return the size of the list (the amount of active clients)
     */
    public int getConnectedClientCount(){
        return activeClients.size();
    }

    /**
     * Method that checks whether there are active clients or not. This is required in order to determine when the server can shut down and when
     * it cannot.
     * @return true if there are connected clients or false otherwise.
     */
    public boolean hasConnectedClients(){
        return !activeClients.isEmpty();
    }

    /**
     * Method that removes a client from the list of active clients. The method receives a ClientHandler method which is removed from the list.
     * @param handler CLientHandler object.
     */
    public void removeClient(ClientHandler handler){
        activeClients.remove(handler);
    }

    /**
     * Method that stops the server.
     * @param forcedClose boolean variable that is true whenever we are forced to close the server or false otherwise.
     * @throw IOException
     */
    public void stop(boolean forcedClose) throws IOException{
        // If we are not forced to stop the server and there are client/s connected, we throw an exception
        if(!forcedClose && hasConnectedClients()){
            throw new IllegalStateException("There are still " + getConnectedClientCount() + " connected client(s).");
        }

        running = false;
        // If the server socket is not null and it is not close already, we close it
        if(serverSocket != null && !serverSocket.isClosed()){
            serverSocket.close();
        }

        // After closing the server, we close all the active clients (if it has)
        if(hasConnectedClients()){
            for(ClientHandler client : activeClients){
                client.closeQuietly();
            }
            activeClients.clear();

        }
    }
}