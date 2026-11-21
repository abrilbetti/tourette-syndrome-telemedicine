package org.tourette.server.ui.controller;

import org.tourette.common.model.*;
import org.tourette.common.model.enums.Role;
import org.tourette.common.ui.CommonActions;
import org.tourette.common.ui.LoginActions;
import org.tourette.common.ui.view.AppFrame;
import org.tourette.server.ui.view.AdminMainPanel;


public class AdminController implements LoginActions {
    private AppFrame appFrame;
    private String tempUsername; // This variables will store the username and password of the admin
    private String tempPassword;
    private User loggedInAdmin;
    private AdminMainPanel mainPanelAdmin;


    public void setAppFrame(AppFrame appFrame) {
        this.appFrame = appFrame;
    }

    @Override
    public void login(String username, String password) {
        // Temporary feedback for testing purposes
        // Later, this is where you will call your ServerConnection!
        System.out.println("Attempting login for: " + username);
        // TODO CALL A METHOD THAT RETRIEVES THE INFORMATION OF THE PATIENT WITH THE INTRODUCED USERNAME FROM THE DATABASE
        /*
        TODO do "printWriter.println("getUserByUsername")" -->  command for the server, which receives it and internally (in an if)
          does:
           if(command.equalsIgnoreCase("getUserByUsername"){
                User user = UserManagerJDBC.getUserByUsername()
                if(user.getRole() == Doctor){
                    // send message of type REQUEST: printWriter.println("showMainPanelDoctor")
                    //
                }
           }
          Now the server sends a SEND message: where it sends the
         */
        // when this method is ready, we should do:
        /*
        loggedInPatient = server.JDBCConnection.getPatientFromUsername();
        &&&& REMOVE THE LINE BELOW SINCE IT IS CREATING AN IMAGINARY PATIENT
         */
        loggedInAdmin = new User(1, "adminTooCool", "securePassword", Role.ADMIN);
        mainPanelAdmin = new AdminMainPanel(this, loggedInAdmin);

        appFrame.addCard(mainPanelAdmin, "ADMIN_MAIN_DASHBOARD");
        showMainPanelAdmin(); // method that shows the admins principal dashboard
    }

    @Override
    public void showLoginScreen(){
        if (appFrame != null) {
            appFrame.showScreen("LOGIN");
        }
    }


    @Override
    public void showPasswordUpdateScreen(String username, String newPassword){
        if (appFrame != null) {
            appFrame.showScreen("UPDATE_PASSWORD");
        }
        // TODO complete with BACKEND --> call the function of the server connection that updates the doctor's password
    }

    public void showMainPanelAdmin(){
        if (appFrame != null) {
            appFrame.showScreen("ADMIN_MAIN_DASHBOARD");
        }
    }

    /**
     * Method that disconnects the user (admin) from the application
     */
    public void disconnect(){
        loggedInAdmin = null;
        showLoginScreen();
        // TODO THIS METHOD SHOULD ALSO DISCONNECT THE SERVER???
    }

    public void startServer(){
        // TODO COMPLETE THIS METHOD THAT CONNECTS THE SERVER
    }

    public void stopServer(){
        // TODO COMPLETE THIS METHOD THAT DISCONNECTS THE SERVER
    }
}