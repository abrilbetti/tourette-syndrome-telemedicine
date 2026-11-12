package patient.ui.controller;

import org.tourette.common.model.Gender;
import org.tourette.common.model.Role;
import patient.model.Patient;
import patient.ui.PatientActions;
import org.tourette.common.ui.view.AppFrame;
import patient.ui.view.AccountSettingsPanel;
import patient.ui.view.MainPanelPatient;

import javax.swing.*;
import java.time.LocalDate;

public class PatientController implements PatientActions {
    private AppFrame appFrame;
    private String tempUsername; // This variables will store the username and password of the Client we are registering
    private String tempPassword;
    private Patient loggedInPatient;
    private MainPanelPatient mainPanelPatient;

    public void setAppFrame(AppFrame appFrame) {
        this.appFrame = appFrame;
    }

    @Override
    public void login(String username, String password) {
        // Temporary feedback for testing purposes
        // Later, this is where you will call your ServerConnection!
        System.out.println("Attempting login for: " + username);
        // TODO CALL A METHOD THAT RETRIEVES THE INFORMATION OF THE PATIENT WITH THE INTRODUCED USERNAME FROM THE DATABASE
        // when this method is ready, we should do:
        /*
        loggedInPatient = server.JDBCConnection.getPatientFromUsername();
        &&&& REMOVE THE LINE BELOW SINCE IT IS CREATING AN IMAGINARY PATIENT
         */
        loggedInPatient = new Patient(1, "name", "surname", "email", LocalDate.of(2000,12,8), "phoneNumber", Gender.MALE);
        mainPanelPatient = new MainPanelPatient(loggedInPatient, this);

        appFrame.addCard(mainPanelPatient, "PATIENT_MAIN_DASHBOARD");
        showMainPanelPatient(); // method that shows the patients principal dashboard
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

    @Override
    public void showMainPanelPatient(){
        if (appFrame != null) {
            appFrame.showScreen("PATIENT_MAIN_DASHBOARD");
        }

        if(mainPanelPatient != null) {
            mainPanelPatient.refreshPatientData();
        }
    }

    // Method used to update a patient's personal information
    @Override
    public void updatePatientData(String name, String surname, String email, String telephone, String dob) {
        // TODO CALL THE JDBC METHODS THAT UPDATE THE PATIENT'S DATA IN THE DB !!!

        loggedInPatient.setName(name);
        loggedInPatient.setSurname(surname);
        loggedInPatient.setEmail(email);
        loggedInPatient.setPhoneNumber(telephone);
        loggedInPatient.setDateOfBirth(LocalDate.parse(dob));

        if(mainPanelPatient != null) {
            mainPanelPatient.refreshPatientData();
        }

        JOptionPane.showMessageDialog(appFrame, "Account settings updated successfully!"); // success message

        showMainPanelPatient(); // we redirect the patient to its principal panel once data has been changed.
    }

    // Method used for showing the patient the settings panel (where they can change their personal data)
    @Override
    public void showAccountSettingsScreen(){
        AccountSettingsPanel settingsPanel = new AccountSettingsPanel(loggedInPatient, this);

        if (appFrame != null) {
            appFrame.addCard(settingsPanel, "PATIENT_SETTINGS");
            appFrame.showScreen("PATIENT_SETTINGS");
        }
    }

    // These 2 functions are used to show the user the "My doctor" or "Find a doctor" panel.
    @Override
    public void showDoctorSearchDialog(){

    }
    @Override
    public void showAssignedDoctorDetailsDialog(){

    }

    @Override
    public void disconnect(){
        loggedInPatient = null;
        showLoginScreen();
    }

    @Override
    public void registerSymptomsAndSignals(){

    }

    @Override
    public void showMedicalReports(){

    }
}
