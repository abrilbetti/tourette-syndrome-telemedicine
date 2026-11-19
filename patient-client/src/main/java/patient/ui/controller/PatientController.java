package patient.ui.controller;

import org.tourette.common.model.*;
import org.tourette.common.model.enums.AccountStatus;
import org.tourette.common.model.enums.DoctorSpecialty;
import org.tourette.common.model.enums.Gender;
import org.tourette.common.model.enums.Role;
import org.tourette.common.model.MonitoringSession;
import org.tourette.common.model.enums.MonitoringState;
import org.tourette.common.model.Patient;
import org.tourette.common.model.enums.SignalMeasured;
import patient.service.PDFReportGenerator;
import patient.ui.PatientActions;
import org.tourette.common.ui.view.AppFrame;
import patient.ui.view.*;

import javax.swing.*;
import java.io.File;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class PatientController implements PatientActions {
    private AppFrame appFrame;
    private String tempUsername; // This variables will store the username and password of the Client we are registering
    private String tempPassword;
    private Patient loggedInPatient;
    private MainPanelPatient mainPanelPatient;
    // Attribute to handle the messages received by the user
    private List<Notification> receivedNotifications = new ArrayList<>();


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
        loggedInPatient = new Patient(1, "name", "surname", "email", LocalDate.of(2000,12,8), "phoneNumber", Gender.MALE);
        mainPanelPatient = new MainPanelPatient(loggedInPatient, receivedNotifications,this);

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
    public void registerDoctor(String name, String surname, String email, String specialty, String gender) {
        // TODO call the method that adds a doctor to the database with the information received as parameter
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
        // TODO call a function of the JDBC that returns a list of doctors
        // List<Doctor> availableDoctors = getAvailableDoctors();
        List<Doctor> availableDoctors = new ArrayList<>();

        // TODO: when we have set the JDBC function of getAvailableDoctors() remove the lines until the following TODO

        // I use this constructor so that the doctors I am creating will be "available" and, therefore, shown to the patient
        Doctor doctor1 = new Doctor(1, "Kate", "White", "katey@gmail.com", DoctorSpecialty.GENERAL_PRACTICE, Gender.FEMALE, AccountStatus.APPROVED);
        Doctor doctor2 = new Doctor(2, "John", "Lopez", "johnny@gmail.com", DoctorSpecialty.NEUROLOGY, Gender.MALE, AccountStatus.APPROVED);
        Doctor doctor3 = new Doctor(3, "Julian", "Alvarez", "laarana@gmail.com", DoctorSpecialty.PEDIATRICS, Gender.MALE, AccountStatus.APPROVED);
        Doctor doctor4 = new Doctor(4, "Emiliano", "Martinez", "dibu@gmail.com", DoctorSpecialty.PSYCHIATRY, Gender.MALE, AccountStatus.APPROVED);
        Doctor doctor5 = new Doctor(5, "Luciana", "Aymar", "lucha@gmail.com", DoctorSpecialty.GENERAL_PRACTICE, Gender.FEMALE, AccountStatus.APPROVED);

        availableDoctors.add(doctor1);
        availableDoctors.add(doctor2);
        availableDoctors.add(doctor3);
        availableDoctors.add(doctor4);
        availableDoctors.add(doctor5);
        // TODO remove above lines until here

        FindADoctorPanel findADoctorPanel = new FindADoctorPanel(availableDoctors, this);


        if(appFrame != null) {
            appFrame.addCard(findADoctorPanel, "FIND_DOCTOR");
            appFrame.showScreen("FIND_DOCTOR");
        }
    }

    @Override
    public void assignDoctorToPatient(int doctorID){
        loggedInPatient.setAssignedDoctorID(doctorID);
        // TODO also call the JDBC method that sets the doctor for the patient in the database
    }

    @Override
    public void showAssignedDoctorDetailsDialog(){
        // TODO: Fetch the actual Doctor object from the database using loggedInPatient.getAssignedDoctorID()

        Doctor assignedDoc;
        if(loggedInPatient.getAssignedDoctorID() == 1){
            assignedDoc = new Doctor(1, "Kate", "White", "katey@gmail.com", DoctorSpecialty.GENERAL_PRACTICE, Gender.FEMALE, AccountStatus.APPROVED);
        } else if(loggedInPatient.getAssignedDoctorID() == 2){
            assignedDoc = new Doctor(2, "John", "Lopez", "johnny@gmail.com", DoctorSpecialty.NEUROLOGY, Gender.MALE, AccountStatus.APPROVED);
        } else if(loggedInPatient.getAssignedDoctorID() == 3){
            assignedDoc = new Doctor(3, "Julian", "Alvarez", "laarana@gmail.com", DoctorSpecialty.PEDIATRICS, Gender.MALE, AccountStatus.APPROVED);
        } else if(loggedInPatient.getAssignedDoctorID() == 4){
            assignedDoc = new Doctor(4, "Emiliano", "Martinez", "dibu@gmail.com", DoctorSpecialty.PSYCHIATRY, Gender.MALE, AccountStatus.APPROVED);
        }else{
            assignedDoc = new Doctor(5, "Luciana", "Aymar", "lucha@gmail.com", DoctorSpecialty.GENERAL_PRACTICE, Gender.FEMALE, AccountStatus.APPROVED);
        }

        MyDoctorPanel myDoctorPanel = new MyDoctorPanel(assignedDoc, this);
        if (appFrame != null) {
            appFrame.addCard(myDoctorPanel, "MY_DOCTOR");
            appFrame.showScreen("MY_DOCTOR");
        }
    }

    @Override
    public void showContactWindow(){
        // TODO DO THIS WINDOW
    }

    @Override
    public void disconnect(){
        loggedInPatient = null;
        showLoginScreen();
    }

    @Override
    public void registerSignsAndSymptoms(){
        RegisterSignsAndSymptomsPanel registerSignsAndSymptomsPanel = new RegisterSignsAndSymptomsPanel(this); // this refers
        //to the current PatientController object. We can pass our controller as the argument because it implements the
        //PatientActions interface

        if(appFrame !=null){
            appFrame.addCard(registerSignsAndSymptomsPanel, "REGISTER_SIGNS_AND_SYMPTOMS"); // a card allows several panels
            //to occupy the same display area, while only one is visible at a time (it is like a small tab)
            appFrame.showScreen("REGISTER_SIGNS_AND_SYMPTOMS");
        }
    }

    @Override
    public void submitSignsAndSymptoms(SignsAndSymptoms signsAndSymptomsQuestionnaire){
        // TODO THIS LINES ABOVE ARE TEMPORARY --------- (replace them until the next TODO line)
        // NOTE: this lines are being printed in the console, not displayed in the application
        System.out.println("QUESTIONNAIRE RECEIVED");

        System.out.println("Motor tics: " + signsAndSymptomsQuestionnaire.getHasMotorTics());
        System.out.println("Vocal tics: " + signsAndSymptomsQuestionnaire.getHasVocalTics());
        System.out.println("Tic severity: " + signsAndSymptomsQuestionnaire.getTicSeverityLevel());

        System.out.println("Muscle tension: " + signsAndSymptomsQuestionnaire.getHasMuscleTension());
        System.out.println("Premonitory urge: " + signsAndSymptomsQuestionnaire.getHasPremonitoryUrge());

        System.out.println("Stress level: " + signsAndSymptomsQuestionnaire.getStressLevel());
        System.out.println("Fatigue level: " + signsAndSymptomsQuestionnaire.getFatigueLevel());
        System.out.println("Daily-life interference: " + signsAndSymptomsQuestionnaire.getDailyLifeInterferenceLevel());

        // TODO ----------------------------------------
        //  when client-server communication is implemented, replace the lines above with the logic that sends the questionnaire through a socket
    }

    @Override
    public void showMedicalReports(){
        // TODO call a JDBC method that retrieves the patient's MonitoringSession objects in a list.
        // Until the JDBC method is implemented and included here, we will mock some MonitoringSession objects
        List<MonitoringSession> monitoringSessionList = new ArrayList<>();

        LocalDateTime startTime = LocalDateTime.of(2026, 11, 13, 20, 20);
        LocalDateTime endTime = LocalDateTime.of(2026, 11, 13, 20, 35);
        LocalDateTime endTime2 = LocalDateTime.of(2026, 11, 13, 22, 40);
        LocalDateTime endTime3 = LocalDateTime.of(2026, 11, 13, 21, 10);

        MonitoringSession session1 = new MonitoringSession(1, loggedInPatient.getPatientID(), startTime, endTime, MonitoringState.COMPLETED, SignalMeasured.ECG, 1);
        MonitoringSession session2 = new MonitoringSession(2, loggedInPatient.getPatientID(), startTime, endTime2, MonitoringState.COMPLETED, SignalMeasured.ECG, 2);
        MonitoringSession session3 = new MonitoringSession(3, loggedInPatient.getPatientID(), startTime, endTime3, MonitoringState.COMPLETED, SignalMeasured.EMG, 1);

        monitoringSessionList.add(session1);
        monitoringSessionList.add(session2);
        monitoringSessionList.add(session3);

        MedicalReportsPanel medicalReportsPanel = new MedicalReportsPanel(monitoringSessionList, this);

        if (appFrame != null) {
            appFrame.addCard(medicalReportsPanel, "MEDICAL_REPORTS");
            appFrame.showScreen("MEDICAL_REPORTS");
        }
    }

    @Override
    public void exportSessionsAsPDF(List<MonitoringSession> sessionsToBeExportedAsPDF){
        // First, we check if there are any sessions in the list received as parameter
        if (sessionsToBeExportedAsPDF == null || sessionsToBeExportedAsPDF.isEmpty()) {
            JOptionPane.showMessageDialog(
                    appFrame,
                    "No sessions selected for export.",
                    "Warning",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        // Once we've made sure the list contains sessions to export, we ask the user to choose a destination path
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Save " + loggedInPatient.getName() + " " + loggedInPatient.getSurname()+ "'s Medical Reports as PDF");
        fileChooser.setSelectedFile(new File("" + loggedInPatient.getName() + loggedInPatient.getSurname() + "_Medical_Reports.pdf"));

        int userSelection = fileChooser.showSaveDialog(appFrame);
        // If the user clicks save, then we export the file
        if (userSelection == JFileChooser.APPROVE_OPTION) {
            File fileToSave = fileChooser.getSelectedFile();

            try{
                // Call PDF generation utility
                PDFReportGenerator pdfGenerator = new PDFReportGenerator();
                pdfGenerator.generateReportsPDF(loggedInPatient, sessionsToBeExportedAsPDF, fileToSave);

                // If the PDF was correctly exported, then we show the following message
                JOptionPane.showMessageDialog(
                        appFrame,
                        "PDF successfully exported to: " + fileToSave.getAbsolutePath(),
                        "Export Successful",
                        JOptionPane.INFORMATION_MESSAGE
                );
            } catch(Exception e){
                // If the exportation was unsuccessful, then we show the following message
                JOptionPane.showMessageDialog(
                        appFrame,
                        "Error generating PDF: " + e.getMessage(),
                        "Export Error",
                        JOptionPane.ERROR_MESSAGE
                );
                e.printStackTrace();
            }
        }
    }

    @Override
    public void showNotificationCenter(){
        // TODO call the method of patient that retrieves the lists of notifications
        // Instantiate the panel using the live session list and 'this' controller (PatientActions)
        NotificationCenterPanel notificationPanel = new NotificationCenterPanel(receivedNotifications, this);

        // Add the panel to your application frame's card layout and display it
        if (appFrame != null) {
            appFrame.addCard(notificationPanel, "NOTIFICATION_CENTER");
            appFrame.showScreen("NOTIFICATION_CENTER");
        }
    }
}
