package patient.ui.controller;

import org.tourette.common.model.Role;
import patient.ui.PatientActions;
import org.tourette.common.ui.view.AppFrame;
import patient.ui.view.PatientRegistrationPersonalInfoPanel;

import javax.swing.*;

public class PatientController implements PatientActions {
    private AppFrame appFrame;

    public void setAppFrame(AppFrame appFrame) {
        this.appFrame = appFrame;

        PatientRegistrationPersonalInfoPanel regPatientPersonalPanel = new PatientRegistrationPersonalInfoPanel(this);
        appFrame.addCard(regPatientPersonalPanel, "PATIENT_REGISTRATION_PERSONAL");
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
    public void registerPatient(String name, String surname, String gender, String email, String telephone, String dob){
        // TODO HANDLE REGISTRATION LOGIC IN THE BACKEND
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
        if (role == Role.PATIENT) {
            // TODO: Save username/password temporarily if needed for the final registration step
            appFrame.showScreen("REGISTRATION_PERSONAL");
        } else {
            // todo delete this message?
            JOptionPane.showMessageDialog(appFrame,
                    "Please use the Doctor portal for patient registrations.",
                    "Invalid Role",
                    JOptionPane.WARNING_MESSAGE);
            // TODO I SHOULD CHANGE THIS SO THAT REDIRECTS TO THE DOCTOR PERSONAL REGISTRATION STEP
        }
    }
}
