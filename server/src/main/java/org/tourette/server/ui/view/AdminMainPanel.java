package org.tourette.server.ui.view;

import org.tourette.common.model.User;
import org.tourette.server.ui.controller.AdminController;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;


public class AdminMainPanel extends JPanel{
    // Define the colors
    private final Color PRIMARY_BLUE = new Color(11, 60, 93);   // Deep navy
    private final Color ACCENT_BLUE = new Color(29, 138, 201);  // Bright teal-blue
    private final Color BG_COLOR = new Color(245, 247, 250);    // Soft gray-blue

    // Components of the panel
    private JLabel usernameValueLabel;

    private JButton logOutButton;
    private JButton settingsButton;
    private JButton startServer; // TODO IMPLEMENT THIS
    private JButton stopServer; // TODO IMPLEMENT THIS


    private AdminController adminController;
    private User admin;
    // TODO the admin main panel should show what the connection status is: CONNECTED, DISCONNECTED.

    // private List<Notification> notifications;

    public AdminMainPanel(AdminController adminController, User admin) {
        this.adminController = adminController;
        this.admin = admin;

        setLayout(new BorderLayout(0, 15));
        setBackground(BG_COLOR);
        // We add an empty invisible margin around the edges of the panel with 15 pixel spacing from the top, bottom, left and right of the frame
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Set the header panel (logo + title + logout button)
        setHeaderPanel();
        /*
        Set the main content area: left sidebar (with account data and settings button) and 1x2 grid workspace
        (with start & stop server buttons).
         */
        JPanel mainPanel = new JPanel(new BorderLayout(15, 0));
        mainPanel.setBackground(BG_COLOR);
        createAccountSidebarPanel(mainPanel);

        // Set the main workspace
        createWorkspacePanel(mainPanel);

        // Set the listeners
        setUpListeners();

        add(mainPanel, BorderLayout.CENTER);
    }

    private void setHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(Color.WHITE);
        // We are creating a thin, gray-blue (color 220, 225, 230) border around the edge of the panel
        // Also, we create an inner border with 10 pixel spacing with the top/bottom and 15 with the left/right.
        headerPanel.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(220, 225, 230)),
                BorderFactory.createEmptyBorder(18, 15, 18, 15)));

        // Label
        JLabel logoLabel = new JLabel();
        try {
            // Load logo from resources
            ImageIcon originalIcon = new ImageIcon(getClass().getResource("/TicTrack_Logo.png"));
            // Scale logo down
            Image scaledImage = originalIcon.getImage().getScaledInstance(300, -1, Image.SCALE_SMOOTH);
            logoLabel.setIcon(new ImageIcon(scaledImage));
        } catch (Exception e) {
            // Fallback text if logo file isn't found yet
            logoLabel.setText(" [ TicTrack Logo ] ");
            logoLabel.setFont(new Font("Arial", Font.BOLD, 16));
            logoLabel.setForeground(PRIMARY_BLUE);
        }
        //logoLabel.setHorizontalAlignment(SwingConstants.CENTER);
        //title.add(logoLabel);
        headerPanel.add(logoLabel, BorderLayout.WEST);

        JLabel titleLabel = new JLabel("ADMIN DASHBOARD", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(PRIMARY_BLUE);

        headerPanel.add(titleLabel, BorderLayout.CENTER);

        // Log Out button
        logOutButton = new JButton("⏻ Logout");
        logOutButton.setFont(new Font("Arial", Font.BOLD, 18));
        logOutButton.setForeground(Color.WHITE);
        logOutButton.setBackground(PRIMARY_BLUE);
        logOutButton.setBorderPainted(false); // hides the default button border that Swing sets
        logOutButton.setFocusPainted(false); // avoids a focus figure to be drawn around the button's label when it is clicked
        logOutButton.setOpaque(true); // to paint every button's pixel
        headerPanel.add(logOutButton, BorderLayout.EAST);

        add(headerPanel, BorderLayout.NORTH); // We add the panel with the logo, title and disconnect button to the top of the panel.
    }

    private void createAccountSidebarPanel(JPanel mainPanel) {
        JPanel accountSidebarPanel = new JPanel();
        accountSidebarPanel.setLayout(new BoxLayout(accountSidebarPanel, BoxLayout.Y_AXIS));
        accountSidebarPanel.setBackground(Color.WHITE);
        accountSidebarPanel.setPreferredSize(new Dimension(220, 0));
        // In the previous line we set the width of the panel as fixed (220) and a variable height for the panel (0)!!
        accountSidebarPanel.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(220, 225, 230))
                , BorderFactory.createEmptyBorder(15, 15, 15, 15)));

        JLabel accountTitle = new JLabel("My account");
        accountTitle.setFont(new Font("Arial", Font.BOLD, 16));
        accountTitle.setForeground(PRIMARY_BLUE);
        accountTitle.setAlignmentX(Component.LEFT_ALIGNMENT); // we align the title towards the left
        accountSidebarPanel.add(accountTitle);
        accountSidebarPanel.add(Box.createVerticalStrut(15)); // creates a rigid and invisible component that has a fixed height of 15 pixels.
        // This adds vertical space between the "My account" title and the profile data

        // Sidebar components with account data
        usernameValueLabel = addProfileField(accountSidebarPanel, "Username: ", admin.getUsername());

        accountSidebarPanel.add(Box.createVerticalStrut(15));
        settingsButton = new JButton("⚙ Settings");
        // TODO SEE IF THEY SEE THE LOGOS
        settingsButton.setFont(new Font("Arial", Font.BOLD, 16));
        accountSidebarPanel.add(settingsButton);

        mainPanel.add(accountSidebarPanel, BorderLayout.WEST);
    }

    private JLabel addProfileField(JPanel panel, String labelText, String patientsData) {
        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Arial", Font.BOLD, 12));
        label.setForeground(new Color(100, 110, 120));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(label);

        JLabel valueLabel = new JLabel(patientsData);
        valueLabel.setFont(new Font("Arial", Font.PLAIN, 13));
        valueLabel.setForeground(PRIMARY_BLUE);
        valueLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(valueLabel);

        return valueLabel;
    }

    private void createWorkspacePanel(JPanel mainPanel){
        JPanel workspacePanel = new JPanel(new GridLayout());
        workspacePanel.setBackground(BG_COLOR);
        workspacePanel.setBorder(BorderFactory.createLineBorder(new Color(220, 225, 230)));

        // Inner grid so both buttons stay identical in size with a 25px gap
        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 25, 0));
        buttonRow.setBackground(Color.WHITE);

        Dimension buttonSize = new Dimension(180, 50);

        // Button 1 of main workspace: Start the server
        startServer = new JButton("Start server");
        startServer.setPreferredSize(buttonSize); // manually set the size of the button
        startServer.setFont(new Font("Arial", Font.BOLD, 16));
        startServer.setBackground(new Color(46, 160, 67));
        startServer.setForeground(Color.WHITE);
        startServer.setFocusPainted(false);
        startServer.setOpaque(true);
        startServer.setBorderPainted(false);
        buttonRow.add(startServer);


        // Button 2 of main workspace: Register signs & symptoms
        stopServer = new JButton("Stop server");
        stopServer.setPreferredSize(buttonSize); // manually set the size of the button
        stopServer.setFont(new Font("Arial", Font.BOLD, 16));
        stopServer.setBackground(new Color(218, 54, 51));
        stopServer.setForeground(Color.WHITE);
        stopServer.setFocusPainted(false);
        stopServer.setOpaque(true);
        stopServer.setBorderPainted(false);
        buttonRow.add(stopServer);

        // GridBagLayout without fill constraints centers buttonRow at its preferred size
        workspacePanel.add(buttonRow, new GridBagConstraints());
        mainPanel.add(workspacePanel, BorderLayout.CENTER);
    }

    private void setUpListeners() {
        ActionListener listener = new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                Object source = e.getSource();

                if (source == settingsButton) {
                    // redirect to AccountSettingsPanel
                    adminController.showPasswordUpdateScreen(admin.getUsername(), admin.getPassword());
                    // TODO SEE IF THIS IS OK
                } else if (source == logOutButton) {
                    // Redirect to disconnect method
                    adminController.disconnect();
                } else if(source == startServer){
                    adminController.startServer();
                } else if(source == stopServer){
                    adminController.stopServer(); // should this method receive a patientID as parameter?
                }
            }
        };

        settingsButton.addActionListener(listener);
        logOutButton.addActionListener(listener);
        startServer.addActionListener(listener);
        stopServer.addActionListener(listener);
    }
}