package server.network;

import server.protocol.ServerProtocol;

/**
 * Class that coordinates incoming client requests on the server's side: receives raw JSON request
 * messages from the ClientHandler, validates and parses them through ServerProtocol, uses the service
 * layer of the server (for operations such as DB retrieval or insertion), and returns serialized JSON
 * responses.
 */
public class ServerController {

    private final ServerProtocol serverProtocol;

    /**
     * Constructor for ServerController class.
     * @param serverProtocol ServerProtocol object.
     */
    public ServerController(ServerProtocol serverProtocol){
        this.serverProtocol = serverProtocol;
    }


}
