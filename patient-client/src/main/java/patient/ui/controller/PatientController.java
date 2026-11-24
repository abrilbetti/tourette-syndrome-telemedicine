package patient.ui.controller;

import org.tourette.common.exceptions.InvalidInputException;
import org.tourette.common.model.*;
import org.tourette.common.model.enums.AccountStatus;
import org.tourette.common.model.enums.DoctorSpecialty;
import org.tourette.common.model.enums.Gender;
import org.tourette.common.model.enums.Role;
import org.tourette.common.model.MonitoringSession;
import org.tourette.common.model.enums.MonitoringState;
import org.tourette.common.model.Patient;
import org.tourette.common.model.enums.SignalMeasured;
import patient.infrastructure.network.PatientServerConnection;
import patient.infrastructure.protocol.PatientProtocol;
import patient.service.MonitoringService;
import patient.service.NetworkService;
import patient.service.NetworkTask;
import patient.service.PDFReportGenerator;
import patient.ui.PatientActions;
import org.tourette.common.ui.view.AppFrame;
import patient.ui.view.*;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.io.File;
import java.io.IOException;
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
    private List<SignsAndSymptoms> questionnaires = new ArrayList<>(); // TODO delete this since it is only used for the mocking trial
    private MonitoringService monitoringService; // TODO SEE HOW DO I INITIALISE MONITORING SERVICE AND WHERE
    // TODO CHECK WHERE SHOULD WE INCLUDE THIS MAC ADDRESS
    private static final String BITALINO_MAC_ADDRESS = "98:D3:41:FD:4E:E8";

//    private final PatientServerConnection serverConnection;
//    private final NetworkService networkService;
//    private final PatientProtocol patientProtocol;

    /**
     * Constructor of PatientController that receives an object of PatientServerConnection and creates both
     * an object of NetworkService and an instance of PatientProtocol.
     * @param patientServerConnection object of PatientServerConnection.
     */
//    public PatientController(PatientServerConnection patientServerConnection) {
//        this.serverConnection = patientServerConnection;
//        this.networkService = new NetworkService(patientServerConnection);
//        this.patientProtocol = new PatientProtocol();
//
//        try {
//            patientServerConnection.connect();
//        } catch (IOException e) {
//            throw new RuntimeException(e);
//        }
//    }


    /**
     * Method that checks if there is an existent connection between the server and the patient and returns
     * true or false otherwise. This method makes use of the "isConnected" method of PatientServerConnection.
     * This method is used in PatientController, within methods such as "Login", "Register", and "ForgotPassword"
     * which are the first interactions between a user and the app and therefore require a successful connection.
     * That is, this method is called in all the methods that actually send a request to the server over the socket.
     * @return true if there is connection or false otherwise.
     */
//    private boolean ensureConnected(){
//        if (serverConnection == null) {
//            JOptionPane.showMessageDialog(
//                    appFrame,
//                    "Server connection is not configured.",
//                    "Connection Error",
//                    JOptionPane.ERROR_MESSAGE
//            );
//            return false;
//        }
//
//        if (!serverConnection.isConnected()) {
//            try {
//                serverConnection.connect();
//            } catch (IOException e) {
//                JOptionPane.showMessageDialog(
//                        appFrame,
//                        "Unable to connect to the hospital server. Please verify that the server is running.",
//                        "Connection Error",
//                        JOptionPane.ERROR_MESSAGE
//                );
//                return false;
//            }
//        }
//        return true;
//    }


    public void setAppFrame(AppFrame appFrame) {
        this.appFrame = appFrame;
    }

    /**
     * Method that logs in a user whose username and password are received as parameter.
     * Internally, the method communicates with the server and fetches the information of the user according to
     * their username (if exists).
     * If login is successful, the user is redirected to the MainPanelPatient.
     */
    @Override
    public void login(String username, String password) throws InvalidInputException {
        // First, we check if there is an existent connection between the patient and the server
//        if(!ensureConnected()){
//            return;
//        }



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
        mainPanelPatient = new MainPanelPatient(loggedInPatient,this);

        appFrame.addCard(mainPanelPatient, "PATIENT_MAIN_DASHBOARD");
        showMainPanelPatient(); // method that shows the patients principal dashboard
    }

    /**
     * Method that switches the screen to the login panel.
     */
    @Override
    public void showLoginScreen(){
        if (appFrame != null) {
            appFrame.showScreen("LOGIN");
        }
    }

    /**
     * Method that switches the screen to the first step of the registration (the account registration step)
     */
    @Override
    public void showRegistrationAccountScreen(){
        if (appFrame != null) {
            appFrame.showScreen("REGISTRATION_ACCOUNT");
        }
    }

    /**
     * Method that switches screens to show the one where a user can recover/change their password.
     */
    @Override
    public void showPasswordUpdateScreen(String username, String newPassword){
        if (appFrame != null) {
            appFrame.showScreen("UPDATE_PASSWORD");
        }
        // TODO complete with BACKEND --> call the function of the server connection that updates the doctor's password
    }

    /**
     * Method that receives a username, a password and a role by parameter and shows (redirects) the user the appropriate
     * registration step 2 panel (where the user introduces their personal information).
     */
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

    /**
     * Method that receives a name, surname, gender, email, telephone, and date of birth of the user that is registering
     * and sends a request message to the server so that the user is stored in the DB.
     */
    @Override
    public void registerPatient(String name, String surname, String gender, String email, String telephone, String dob) {
         // First, we check if there is an existent connection between the patient and the server
//        if(!ensureConnected()){
//            return;
//        }

        // TODO call the method that adds a patient to the db.
        // TODO send request message to the server
        System.out.println("Registering Patient: " + name + " " + surname + " (" + tempUsername + ")");
        JOptionPane.showMessageDialog(appFrame, "Patient account created successfully!");
        showLoginScreen();
    }

    /**
     * Method that receives a name, surname, email, specialty, and gender of the user that is registering
     * and sends a request message to the server so that the user is stored in the DB.
     */
    @Override
    public void registerDoctor(String name, String surname, String email, String specialty, String gender) {
        // First, we check if there is an existent connection between the patient and the server
//        if(!ensureConnected()){
//            return;
//        }

        // TODO call the method that adds a doctor to the database with the information received as parameter
        System.out.println("Registering Doctor from Patient Portal: " + name + " " + surname + " (" + tempUsername + ")");
        JOptionPane.showMessageDialog(appFrame, "Doctor account created successfully!");
        showLoginScreen();
    }

    /**
     * Method that shows the user the main panel of the patient.
     */
    @Override
    public void showMainPanelPatient(){
        if (appFrame != null) {
            appFrame.showScreen("PATIENT_MAIN_DASHBOARD");
        }

        if(mainPanelPatient != null) {
            mainPanelPatient.refreshPatientData();
        }
    }

    /**
     * Method used to update a patient's personal information.
      */
    @Override
    public void updatePatientData(String name, String surname, String email, String telephone, String dob) {
        // First, we check if there is an existent connection between the patient and the server
//        if(!ensureConnected()){
//            return;
//        }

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

    /**
     * Method used for showing the patient the settings panel (where they can change their personal data)
      */
    @Override
    public void showAccountSettingsScreen(){
        AccountSettingsPanel settingsPanel = new AccountSettingsPanel(loggedInPatient, this);

        if (appFrame != null) {
            appFrame.addCard(settingsPanel, "PATIENT_SETTINGS");
            appFrame.showScreen("PATIENT_SETTINGS");
        }
    }

    /**
     * These 2 functions are used to show the user the "My doctor" or "Find a doctor" panel.
      */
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

    /**
     * Method used to assign a doctor to a patient.
     * @param doctorID ID of the doctor the patient chose.
     */
    @Override
    public void assignDoctorToPatient(int doctorID){
        // First, we check if there is an existent connection between the patient and the server
//        if(!ensureConnected()){
//            return;
//        }

        loggedInPatient.setAssignedDoctorID((Integer)doctorID);
        // TODO also call the JDBC method that sets the doctor for the patient in the database
    }

    /**
     * Method that shows the data of the patient's assigned doctor.
     */

    @Override
    public void showAssignedDoctorDetailsDialog(){
        // First, we check if there is an existent connection between the patient and the server
//        if(!ensureConnected()){
//            return;
//        }

        /*
        Try-catch block that generates a message (jsonRequest), which is used to implement the appropriate method of
        NetworkService that returns an object of NetworkTask. This NetworkTask object is further used to check task
        completion.
        This block also instantiates Timer, in order to check every 50 milliseconds whether the task of, in this case,
        retrieving the MonitoringSessions of a patient, is finished or not and acts based on this.
         */
//        try{
//            // We build the JSON string using PatientProtocol's method.
//            // TODO CALL THE DESERIALIZATION METHOD THAT RETRIEVES A LIST DOCTOR (it should have only 1 entry:
//            // the assigned doctor)
//            ///String jsonRequest = patientProtocol.retrieveAssignedDoctorRequest();
//
//            // We start the background network task.
//            // TODO call the method of network service that is related to the deserialization of MonitoringSession objects
//            ///NetworkTask task = networkService.getAssignedDoctor(jsonRequest);
//
//            // We create a timer that checks every 50 milliseconds if the background task has finished
//            Timer timer = new Timer(50, new java.awt.event.ActionListener(){
//                @Override
//                public void actionPerformed(java.awt.event.ActionEvent e) {
//                    ///if(task.isFinished()){
//                        ((Timer) e.getSource()).stop(); // once it is done, we stop checking
//
//                        ///if(task.getError() != null){
//                            ///JOptionPane.showMessageDialog(appFrame, "Error communicating with server: " + task.getError().getMessage(),
//                                    ///"Network Error", JOptionPane.ERROR_MESSAGE);
//                            return;
//                        }
//                        // If there was not an error, then the questionnaire was sent successfully --> we get the response and output a message
//                        ///String response = task.getResponseFromServer();
//                        ///JOptionPane.showMessageDialog(appFrame, "Monitoring sessions received! Server replied: " + response);
//                    ///}
//               /// }
//            });
//            ///timer.start();
//        } catch(IllegalStateException e){
//            ///JOptionPane.showMessageDialog(appFrame, "Please wait, another request is already running.");
//        }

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

    /**
     * Method that disconnects the client by closing the connection.
     */
    @Override
    public void disconnect(){
        // We close the TCP connection
//        try {
//            if (serverConnection != null) {
//                serverConnection.close();
//            }
//        } catch (IOException e) {
//            e.printStackTrace();
//        }

        loggedInPatient = null;
        showLoginScreen();
    }

    /**
     * Method that shows the panel of registering signs and symptoms.
     */
    @Override
    public void registerSignsAndSymptoms(){
        RegisterSignsAndSymptomsPanel registerSignsAndSymptomsPanel = new RegisterSignsAndSymptomsPanel(loggedInPatient, this); // this refers
        //to the current PatientController object. We can pass our controller as the argument because it implements the
        //PatientActions interface

        if(appFrame !=null){
            appFrame.addCard(registerSignsAndSymptomsPanel, "REGISTER_SIGNS_AND_SYMPTOMS"); // a card allows several panels
            //to occupy the same display area, while only one is visible at a time (it is like a small tab)
            appFrame.showScreen("REGISTER_SIGNS_AND_SYMPTOMS");
        }
    }

    /**
     * Method that sends a signs and symptoms questionnaire to the server.
     * @param signsAndSymptomsQuestionnaire object of the class SignsAndSymptoms that represents a questionnaire.
     */
    @Override
    public void submitSignsAndSymptoms(SignsAndSymptoms signsAndSymptomsQuestionnaire){
        // First, we check if there is an existent connection between the patient and the server
//        if(!ensureConnected()){
//            return;
//        }
//
//        /*
//        Try-catch block that generates a message (jsonRequest), which is used to implement the appropriate method of
//        NetworkService that returns an object of NetworkTask. This NetworkTask object is further used to check task
//        completion.
//        This block also instantiates Timer, in order to check every 50 milliseconds whether the task of, in this case,
//        submitting the questionnaire, is finished or not and acts based on this.
//         */
//        try{
//            // We build the JSON string using PatientProtocol's method.
//            String jsonRequest = patientProtocol.serializeSignsAndSymptoms(signsAndSymptomsQuestionnaire);
//
//            // We start the background network task.
//            NetworkTask task = networkService.submitSignsAndSymptomsQuestionnaire(jsonRequest);
//
//            // We create a timer that checks every 50 milliseconds if the background task has finished
//            Timer timer = new Timer(50, new java.awt.event.ActionListener(){
//                @Override
//                public void actionPerformed(java.awt.event.ActionEvent e) {
//                    if(task.isFinished()){
//                        ((Timer) e.getSource()).stop(); // once it is done, we stop checking
//
//                        if(task.getError() != null){
//                            JOptionPane.showMessageDialog(appFrame, "Error communicating with server: " + task.getError().getMessage(),
//                                    "Network Error", JOptionPane.ERROR_MESSAGE);
//                            return;
//                        }
//                        // If there was not an error, then the questionnaire was sent successfully --> we get the response and output a message
//                        String response = task.getResponseFromServer();
//                        JOptionPane.showMessageDialog(appFrame, "Questionnaire sent! Server replied: " + response);
//                    }
//                }
//            });
//            timer.start();
//        } catch(IllegalStateException e){
//            JOptionPane.showMessageDialog(appFrame, "Please wait, another request is already running.");
//        }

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

        // We redirect the flow to the screen where a user is asked to select what signal/s they want to measure
        showChooseSignalToMonitorScreen(signsAndSymptomsQuestionnaire);
    }

    /**
     * Method that sends a request message to the server and retrieves all the MonitoringSession objects associated
     * to a patient.
     */
    @Override
    public void showMedicalReports(){
        // First, we check if there is an existent connection between the patient and the server
//        if(!ensureConnected()){
//            return;
//        }
        /*
        Try-catch block that generates a message (jsonRequest), which is used to implement the appropriate method of
        NetworkService that returns an object of NetworkTask. This NetworkTask object is further used to check task
        completion.
        This block also instantiates Timer, in order to check every 50 milliseconds whether the task of, in this case,
        retrieving the MonitoringSessions of a patient, is finished or not and acts based on this.
         */
        try{
            // We build the JSON string using PatientProtocol's method.
            // TODO CALL THE DESERIALIZATION METHOD THAT RETRIEVES A LIST OF MONITORING SESSIONS
            ///String jsonRequest = patientProtocol.retrieveMonitoringSessionsRequest();

            // We start the background network task.
            // TODO call the method of network service that is related to the deserialization of MonitoringSession objects
            ///NetworkTask task = networkService.getMonitoringSessions(jsonRequest);

            // We create a timer that checks every 50 milliseconds if the background task has finished
            Timer timer = new Timer(50, new java.awt.event.ActionListener(){
                @Override
                public void actionPerformed(java.awt.event.ActionEvent e) {
                    ///if(task.isFinished()){
                        ((Timer) e.getSource()).stop(); // once it is done, we stop checking

                        ///if(task.getError() != null){
                            ///JOptionPane.showMessageDialog(appFrame, "Error communicating with server: " + task.getError().getMessage(),
                                    ///"Network Error", JOptionPane.ERROR_MESSAGE);
                            return;
                        ///}
                        // If there was not an error, then the questionnaire was sent successfully --> we get the response and output a message
                        ///String response = task.getResponseFromServer();
                        ///JOptionPane.showMessageDialog(appFrame, "Monitoring sessions received! Server replied: " + response);
                    ///}
                }
            });
            timer.start();
        } catch(IllegalStateException e){
            JOptionPane.showMessageDialog(appFrame, "Please wait, another request is already running.");
        }
        // TODO call a JDBC method that retrieves the patient's MonitoringSession objects in a list.
        // Until the JDBC method is implemented and included here, we will mock some MonitoringSession objects
        List<MonitoringSession> monitoringSessionList = new ArrayList<>();

//        LocalDateTime startTime = LocalDateTime.of(2026, 11, 13, 20, 20);
//        LocalDateTime endTime = LocalDateTime.of(2026, 11, 13, 20, 35);
//        LocalDateTime endTime2 = LocalDateTime.of(2026, 11, 13, 22, 40);
//        LocalDateTime endTime3 = LocalDateTime.of(2026, 11, 13, 21, 10);
//
//        SignsAndSymptoms questionnaire1 = new SignsAndSymptoms(1, true, false, 4, true, false, 2, 3, 4);
//        SignsAndSymptoms questionnaire2 = new SignsAndSymptoms(2, true, true, 1, true, true, 4, 2, 2);
//        SignsAndSymptoms questionnaire3 = new SignsAndSymptoms(3, true, false, 3, true, false, 3, 3, 3);
//        SignsAndSymptoms questionnaire4 = new SignsAndSymptoms(4, true, true, 3, true, true, 3, 3, 3);
//        List<SignsAndSymptoms> questionnaires = new ArrayList<>();
//        questionnaires.add(questionnaire1);
//        questionnaires.add(questionnaire2);
//        questionnaires.add(questionnaire3);
//        questionnaires.add(questionnaire4);
//
//        MonitoringSession session1 = new MonitoringSession(1, loggedInPatient.getPatientID(), questionnaire1.getSignsAndSymptomsID(), startTime, endTime, MonitoringState.COMPLETED_MONITORING, SignalMeasured.ECG);
//        MonitoringSession session2 = new MonitoringSession(2, loggedInPatient.getPatientID(), questionnaire2.getSignsAndSymptomsID(), startTime, endTime2, MonitoringState.COMPLETED_MONITORING, SignalMeasured.ECG);
//        MonitoringSession session3 = new MonitoringSession(3, loggedInPatient.getPatientID(), questionnaire3.getSignsAndSymptomsID(), startTime, endTime3, MonitoringState.COMPLETED_MONITORING, SignalMeasured.EMG);
//        MonitoringSession session4 = new MonitoringSession(4, loggedInPatient.getPatientID(), questionnaire4.getSignsAndSymptomsID(), startTime, endTime3, MonitoringState.COMPLETED_MONITORING, SignalMeasured.ECG);
//
//
//        monitoringSessionList.add(session1);
//        monitoringSessionList.add(session2);
//        monitoringSessionList.add(session3);
//        monitoringSessionList.add(session4);

        MedicalReportsPanel medicalReportsPanel = new MedicalReportsPanel(monitoringSessionList, this);

        if (appFrame != null) {
            appFrame.addCard(medicalReportsPanel, "MEDICAL_REPORTS");
            appFrame.showScreen("MEDICAL_REPORTS");
        }
    }

    /**
     * Method that uses the retrieved MonitoringSession objects of showMedicalReport method and generates a PDF file
     * with them that the user can download.
     * @param sessionsToBeExportedAsPDF list of MonitoringSession objects.
     */
    @Override
    public void exportSessionsAsPDF(List<MonitoringSession> sessionsToBeExportedAsPDF, List<SignsAndSymptoms> questionnaires){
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
                pdfGenerator.generateReportsPDF(loggedInPatient, sessionsToBeExportedAsPDF, questionnaires, fileToSave);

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
//        // TODO call the method of patient that retrieves the lists of notifications
//        // Instantiate the panel using the live session list and 'this' controller (PatientActions)
//        NotificationCenterPanel notificationPanel = new NotificationCenterPanel(receivedNotifications, this);
//
//        // Add the panel to your application frame's card layout and display it
//        if (appFrame != null) {
//            appFrame.addCard(notificationPanel, "NOTIFICATION_CENTER");
//            appFrame.showScreen("NOTIFICATION_CENTER");
//        }
    }

    /**
     * Displays the screen where the patient selects which signal(s) to monitor (ECG, EMG, or BOTH) after submitting the signs and symptoms questionnaire.
     *
     * @param questionnaire the submitted SignsAndSymptoms questionnaire associated with the patient's current flow.
     */
    @Override
    public void showChooseSignalToMonitorScreen(SignsAndSymptoms questionnaire) {
        if (appFrame != null) {
            ChooseSignalToMonitorPanel chooseSignalPanel =
                    new ChooseSignalToMonitorPanel(this, questionnaire);
            appFrame.addCard(chooseSignalPanel, "CHOOSE_SIGNAL_TO_MONITOR");
            appFrame.showScreen("CHOOSE_SIGNAL_TO_MONITOR");
        }
    }


    @Override
    public void showStartCancelMonitoringPanel(SignalMeasured signalMeasured, SignsAndSymptoms questionnaire){
        if (appFrame != null) {
            StartCancelMonitoringPanel startCancelMonitoringPanel =
                    new StartCancelMonitoringPanel(loggedInPatient, signalMeasured, questionnaire, this, monitoringService, BITALINO_MAC_ADDRESS);
            appFrame.addCard(startCancelMonitoringPanel, "START_CANCEL_MONITORING_SESSION");
            appFrame.showScreen("START_CANCEL_MONITORING_SESSION");
        }
    }

//    @Override
//    public void handleCancelledMonitoring(){
//        // TODO SET THE STATE OF THE MONITORING TO CANCELLED
//    }
}
