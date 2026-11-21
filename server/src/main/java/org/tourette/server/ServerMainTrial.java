package org.tourette.server;

import org.tourette.common.model.User;
import org.tourette.common.model.enums.Role;
import org.tourette.server.serverJDBC.ConnectionManagerJDBC;
import org.tourette.common.exceptions.StorageException;
import org.tourette.common.ui.view.AppFrame;
import org.tourette.server.ui.controller.AdminController;
import org.tourette.server.ui.view.AdminMainPanel;

import javax.swing.*;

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

        SwingUtilities.invokeLater(() -> {
            // 1. Mock admin user so username label renders without a DB call
            User mockAdmin = new User(1, "adminPreview", "hashedPass", Role.ADMIN);

            // 2. Create controller and AppFrame (which automatically registers LOGIN & UPDATE_PASSWORD cards)
            AdminController adminController = new AdminController();
            AppFrame appFrame = new AppFrame(adminController);
            adminController.setAppFrame(appFrame);

            // 3. Register and immediately show the Admin dashboard card for quick testing
            AdminMainPanel adminPanel = new AdminMainPanel(adminController, mockAdmin);
            appFrame.addCard(adminPanel, "ADMIN_MAIN_DASHBOARD");
            appFrame.showScreen("ADMIN_MAIN_DASHBOARD");

            appFrame.setTitle("TicTrack Server - Admin Portal");
            appFrame.setVisible(true);
        });
    }
}