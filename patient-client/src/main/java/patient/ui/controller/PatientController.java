package patient.ui.controller;

import org.tourette.common.model.Role;
import patient.ui.PatientActions;
import org.tourette.common.ui.view.AppFrame;

import javax.swing.*;

public class PatientController implements PatientActions {
    private AppFrame appFrame;
    private String tempUsername; // This variables will store the username and password of the Client we are registering
    private String tempPassword;

    public void setAppFrame(AppFrame appFrame) {
        this.appFrame = appFrame;

//        PatientRegistrationPersonalInfoPanel regPatientPersonalPanel = new PatientRegistrationPersonalInfoPanel(this);
//        appFrame.addCard(regPatientPersonalPanel, "PATIENT_REGISTRATION_PERSONAL");
        /*
        DoctorRegistrationPersonalInfoPanel regDoctorPersonalPanel = new DoctorRegistrationPersonalInfoPanel(this);
        appFrame.addCard(regDoctorPersonalPanel, "DOCTOR_REGISTRATION_PERSONAL");

         */
    }

    @Override
    public void login(String username, String password) {
        // Temporary feedback for testing purposes
        // Later, this is where you will call your ServerConnection!
        System.out.println("Attempting login for: " + username);
        JOptionPane.showMessageDialog(appFrame,
                "Login clicked for user: " + username + "\n(Network implementation pending)",
                "Info",
                JOptionPane.INFORMATION_MESSAGE);
    }

    @Override
    public void showLoginScreen(){
        if (appFrame != null) {
            appFrame.showScreen("LOGIN");
        }
    }

    @Override
    public void showRegistrationAccountScreen(){
        if (appFrame != null) {
            appFrame.showScreen("REGISTRATION_ACCOUNT");
        }
    }

    @Override
    public void showPasswordUpdateScreen(String username, String newPassword){
        if (appFrame != null) {
            appFrame.showScreen("UPDATE_PASSWORD");
        }
        // TODO complete with BACKEND --> call the function of the server connection that updates the doctor's password
    }

    @Override
    public void handleRegistrationStep1(String username, String password, Role role) {
        this.tempUsername = username;
        this.tempPassword = password;

        if (role == Role.PATIENT) {
            appFrame.showScreen("REGISTRATION_PERSONAL_PATIENT");
        } else {
            appFrame.showScreen("REGISTRATION_PERSONAL_DOCTOR");
        }
    }

    @Override
    public void registerPatient(String name, String surname, String gender, String email, String telephone, String dob) {
        System.out.println("Registering Patient: " + name + " " + surname + " (" + tempUsername + ")");
        JOptionPane.showMessageDialog(appFrame, "Patient account created successfully!");
        showLoginScreen();
    }

    @Override
    public void registerDoctor(String name, String surname, String specialty, String gender) {
        System.out.println("Registering Doctor from Patient Portal: " + name + " " + surname + " (" + tempUsername + ")");
        JOptionPane.showMessageDialog(appFrame, "Doctor account created successfully!");
        showLoginScreen();
    }
}
