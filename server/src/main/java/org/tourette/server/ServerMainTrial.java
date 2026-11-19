package org.tourette.server;

import org.tourette.server.serverJDBC.ConnectionManagerJDBC;
import org.tourette.common.exceptions.StorageException;

public class ServerMainTrial {

    public static void main(String[] args) {
        try {
            // Calling the default constructor uses your specified path: server/db/TicTrackDB.db
            ConnectionManagerJDBC dbManager = new ConnectionManagerJDBC();

            System.out.println("\n SUCCESS: Database connection and tables created successfully!");
            System.out.println("Location: server/db/TicTrackDB.db");

        } catch (StorageException e) {
            System.err.println("\n ERROR: Failed to initialize the database.");
            e.printStackTrace();
        }
    }
}