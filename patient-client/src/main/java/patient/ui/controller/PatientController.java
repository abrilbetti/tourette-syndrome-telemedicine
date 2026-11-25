package patient.ui.controller;

import org.tourette.common.exceptions.InvalidInputException;
import org.tourette.common.model.*;
import org.tourette.common.model.enums.DoctorSpecialty;
import org.tourette.common.model.enums.Gender;
import org.tourette.common.model.enums.Role;
import org.tourette.common.model.MonitoringSession;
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
import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PatientController implements PatientActions {
    private AppFrame appFrame;

    private Patient loggedInPatient;
    private User registeredUser;

    private MainPanelPatient mainPanelPatient;

    private List<SignsAndSymptoms> questionnaires = new ArrayList<>(); // TODO delete this since it is only used for the mocking trial
    private MonitoringService monitoringService; // TODO SEE HOW DO I INITIALISE MONITORING SERVICE AND WHERE

    // TODO CHECK WHERE SHOULD WE INCLUDE THIS MAC ADDRESS
    private static final String BITALINO_MAC_ADDRESS = "98:D3:41:FD:4E:E8";

    private final PatientServerConnection patientServerConnection;
    private final NetworkService networkService;
    private final PatientProtocol patientProtocol;

    /**
     * Constructor of PatientController that receives an object of PatientServerConnection and creates both
     * an object of NetworkService and an instance of PatientProtocol.
     * @param patientServerConnection object of PatientServerConnection.
     */
    public PatientController(PatientServerConnection patientServerConnection) {
        this.patientServerConnection = patientServerConnection;
        this.networkService = new NetworkService(patientServerConnection);
        this.patientProtocol = new PatientProtocol();
        //this.monitoringService = new MonitoringService();
        // TODO INITIALIZE MONITORING SERVICE

        try {
            patientServerConnection.connect();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }


    /**
     * Method that checks if there is an existent connection between the server and the patient and returns
     * true or false otherwise. This method makes use of the "isConnected" method of PatientServerConnection.
     * This method is used in PatientController, within methods such as "Login", "Register", and "ForgotPassword"
     * which are the first interactions between a user and the app and therefore require a successful connection.
     * That is, this method is called in all the methods that actually send a request to the server over the socket.
     * @return true if there is connection or false otherwise.
     */
    private boolean ensureConnected(){
        if (patientServerConnection == null) {
            JOptionPane.showMessageDialog(
                    appFrame,
                    "Server connection is not configured.",
                    "Connection Error",
                    JOptionPane.ERROR_MESSAGE
            );
            return false;
        }

        if (!patientServerConnection.isConnected()) {
            try {
                patientServerConnection.connect();
            } catch (IOException e) {
                JOptionPane.showMessageDialog(
                        appFrame,
                        "Unable to connect to the hospital server. Please verify that the server is running.",
                        "Connection Error",
                        JOptionPane.ERROR_MESSAGE
                );
                return false;
            }
        }
        return true;
    }


    public void setAppFrame(AppFrame appFrame) {
        this.appFrame = appFrame;
    }

    // BUSINESS LOGIC METHODS

    /**
     * Method that logs in a user whose username and password are received as parameter.
     * Internally, the method communicates with the server and fetches the information of the user according to
     * their username (if exists).
     * If login is successful, the user is redirected to the MainPanelPatient.
     */
    @Override
    public void login(String username, String password) throws InvalidInputException {
        // First, we check if there is an existent connection between the patient and the server
        if(!ensureConnected()){
            return;
        }

        try {
            // We create the login JSON request
            String jsonRequest = patientProtocol.serializeLogin(username, password);
            // TODO CHANGE THE NAME OF THE METHOD BEING CALLED BELOW --> use the method of NetworkService that receives a single string as parameter
            // Start the background network task on NetworkService --> prevents overlapping requests
            NetworkTask task = networkService.submitSignsAndSymptomsQuestionnaire(jsonRequest);

            // We create a Timer object that will check task completion every 50 ms
            Timer timer = new Timer(50, new java.awt.event.ActionListener() {
                @Override
                public void actionPerformed(java.awt.event.ActionEvent e) {
                    // If the task is finished, we exit the method
                    if (!task.isFinished()) {
                        return;
                    }
                    // Stop polling (counting) once the task is done
                    ((Timer) e.getSource()).stop();

                    // If the task failed (transport / socket-level errors), we show a message and exit the method
                    if (task.getError() != null) {
                        JOptionPane.showMessageDialog(
                                appFrame,
                                "Error communicating with server: " + task.getError().getMessage(),
                                "Network Error",
                                JOptionPane.ERROR_MESSAGE
                        );
                        return;
                    }

                    // We retrieve a response form the server
                    try {
                        String response = task.getResponseFromServer();
                        // We deserialize the response obtained from the server and store it in a Patient object
                        loggedInPatient = patientProtocol.deserializeLogin(response);

                        // We display the patient's dashboard after successful login
                        showMainPanelPatient();
                    } catch (IllegalArgumentException | IllegalStateException | com.google.gson.JsonParseException ex) {
                        JOptionPane.showMessageDialog(
                                appFrame,
                                "Login failed: " + ex.getMessage(),
                                "Login Error",
                                JOptionPane.ERROR_MESSAGE
                        );
                    }
                }
            });
            timer.start();
        } catch (IllegalArgumentException | IllegalStateException ex) {
            JOptionPane.showMessageDialog(
                    appFrame,
                    ex.getMessage(),
                    "Login Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }

        // TODO: DELETE THE LINES BELOW ONCE THE LOGIN METHOD WORKS FINE
//        loggedInPatient = new Patient(1, "name", "surname", "email", LocalDate.of(2000,12,8), "phoneNumber", Gender.MALE);
//        mainPanelPatient = new MainPanelPatient(loggedInPatient,this);
//
//        appFrame.addCard(mainPanelPatient, "PATIENT_MAIN_DASHBOARD");
//        showMainPanelPatient(); // method that shows the patients principal dashboard
    }


    // TODO ADD REGISTER USER AND CONNECT PROPERLY WITH ACCOUNT REGISTER PANEL

    /**
     * Method that receives a user and sends the request to the served so the patient is stored in the DB. Then, the
     * assigned userID is retrieved and set to the local user object and used to create the Doctor or Patient object.
     * Then, the method shows (redirects) the user to the appropriate registration step 2 panel (where the user introduces their personal information).
     */
    @Override
    public void registerUser(User user) {
        // First, we check if there is an existent connection between the patient and the server
        if(!ensureConnected()){
            return;
        }

        // Initialise the registeredUser field of PatientController to the user object of this method
        this.registeredUser = user;

        /*
        Try-catch block that generates a message (jsonRequest), which is used to implement the appropriate method of
        NetworkService that returns an object of NetworkTask. This NetworkTask object is further used to check task
        completion.
        This block also instantiates Timer, in order to check every 50 milliseconds whether the task of, in this case,
        registering the user, is finished or not and acts based on this.
         */
        try {
            // We create the serialize register user JSON request
            String jsonRequest = patientProtocol.serializeUserRegistration(user);
            // TODO CHANGE THE NAME OF THE METHOD BEING CALLED BELOW --> use the method of NetworkService that receives a single string as parameter
            // Start the background network task on NetworkService --> prevents overlapping requests
            NetworkTask task = networkService.submitSignsAndSymptomsQuestionnaire(jsonRequest);

            // We create a Timer object that will check task completion every 50 ms
            Timer timer = new Timer(50, new java.awt.event.ActionListener() {
                @Override
                public void actionPerformed(java.awt.event.ActionEvent e) {
                    // If the task is finished, we exit the method
                    if (!task.isFinished()) {
                        return;
                    }
                    // Stop polling (counting) once the task is done
                    ((Timer) e.getSource()).stop();

                    // If the task failed (transport / socket-level errors), we show a message and exit the method
                    if (task.getError() != null) {
                        JOptionPane.showMessageDialog(
                                appFrame,
                                "Error communicating with server: " + task.getError().getMessage(),
                                "Network Error",
                                JOptionPane.ERROR_MESSAGE
                        );
                        return;
                    }

                    // We retrieve a response form the server
                    try {
                        // Response is the assigned userID
                        String response = task.getResponseFromServer();
                        // We deserialize the response obtained from the server and store it in a String
                        // TODO MAKE SURE THAT THE METHOD CALLED BELOW RETURNS AN OBJECT OF DOCTOR
                        // TODO CHECK IF THE DESERIALIZATION METHOD RETURNS AND INT OR AN INTEGER
                        Integer userID = patientProtocol.deserializeUserRegistration(response);
                        // NOTE: local variables references from an inner class must be final or effectively final

                        // I set the userID locally to the one the DB assigned for the user received as parameter
                        user.setUserID(userID);

                        // Initialise the registeredUser's ID  to the retrieved userID
                        registeredUser.setUserID(userID);

                        // I redirect the user to the dashboard that applies according to their role
                        if(appFrame != null) {
                            if (user.getRole() == Role.PATIENT) {
                                appFrame.showScreen("REGISTRATION_PERSONAL_PATIENT");
                            } else {
                                appFrame.showScreen("REGISTRATION_PERSONAL_DOCTOR");
                            }
                        }

                    } catch (IllegalArgumentException | IllegalStateException | com.google.gson.JsonParseException ex) {
                        JOptionPane.showMessageDialog(
                                appFrame,
                                "User's registration data failed: " + ex.getMessage(),
                                "User's Registration Error",
                                JOptionPane.ERROR_MESSAGE
                        );
                    }
                }
            });
            timer.start();
        } catch (IllegalArgumentException | IllegalStateException ex) {
            JOptionPane.showMessageDialog(
                    appFrame,
                    ex.getMessage(),
                    "User's Registration Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
        // If the registration was unsuccessful, we redirect the user to the login screen
        showLoginScreen();
    }

    /**
     * Method that receives the fields of a Patient object, creates the Patient object and sends a request
     * message to the server so that the user is stored in the DB.
     */
    @Override
    public void registerPatient(String name, String surname, String gender, String email, String phone, String dob) throws InvalidInputException {
        // First, we check if there is an existent connection between the patient and the server
        if(!ensureConnected()){
            return;
        }

        if (registeredUser == null || registeredUser.getUserID() == null) {
            JOptionPane.showMessageDialog(
                    appFrame,
                    "Missing registered user ID. Please complete Step 1 again.",
                    "Registration Error",
                    JOptionPane.ERROR_MESSAGE
            );
            showRegistrationAccountScreen();
            return;
        }

        Patient patient = new Patient((int)registeredUser.getUserID(), name, surname, email, LocalDate.parse(dob), phone, Gender.valueOf(gender));

        // TODO call the method that adds a patient to the db.
        // TODO send request message to the server
        /*
        Try-catch block that generates a message (jsonRequest), which is used to implement the appropriate method of
        NetworkService that returns an object of NetworkTask. This NetworkTask object is further used to check task
        completion.
        This block also instantiates Timer, in order to check every 50 milliseconds whether the task of, in this case,
        registering the patient, is finished or not and acts based on this.
         */
        try {
            // We create the serialize register patient JSON request
            String jsonRequest = patientProtocol.serializeRegisterPatient(patient);
            // TODO CHANGE THE NAME OF THE METHOD BEING CALLED BELOW --> use the method of NetworkService that receives a single string as parameter
            // Start the background network task on NetworkService --> prevents overlapping requests
            NetworkTask task = networkService.submitSignsAndSymptomsQuestionnaire(jsonRequest);

            // We create a Timer object that will check task completion every 50 ms
            Timer timer = new Timer(50, new java.awt.event.ActionListener() {
                @Override
                public void actionPerformed(java.awt.event.ActionEvent e) {
                    // If the task is finished, we exit the method
                    if (!task.isFinished()) {
                        return;
                    }
                    // Stop polling (counting) once the task is done
                    ((Timer) e.getSource()).stop();

                    // If the task failed (transport / socket-level errors), we show a message and exit the method
                    if (task.getError() != null) {
                        JOptionPane.showMessageDialog(
                                appFrame,
                                "Error communicating with server: " + task.getError().getMessage(),
                                "Network Error",
                                JOptionPane.ERROR_MESSAGE
                        );
                        return;
                    }

                    // We retrieve a response form the server
                    try {
                        // Response is either "OK" or "ERROR"
                        String response = task.getResponseFromServer();
                        // We deserialize the response obtained from the server and store it in a String
                        // TODO MAKE SURE THAT THE METHOD CALLED BELOW RETURNS AN OBJECT OF DOCTOR
                        // TODO DO I NEED TO DESERIALIZE THE RESPONSE?? bc the response is already a string --> I think yes
                        String deserializedResponse = patientProtocol.deserializeRegisterPatient(response);
                        // NOTE: local variables references from an inner class must be final or effectively final

                        System.out.println("Registering Patient: " + patient.getName() + " " + patient.getSurname());
                        JOptionPane.showMessageDialog(appFrame, "Patient account created successfully!");
                    } catch (IllegalArgumentException | IllegalStateException | com.google.gson.JsonParseException ex) {
                        JOptionPane.showMessageDialog(
                                appFrame,
                                "Patient's registration data failed: " + ex.getMessage(),
                                "Patient's Registration Error",
                                JOptionPane.ERROR_MESSAGE
                        );
                    }
                }
            });
            timer.start();
        } catch (IllegalArgumentException | IllegalStateException ex) {
            JOptionPane.showMessageDialog(
                    appFrame,
                    ex.getMessage(),
                    "Patient's Registration Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }

        showLoginScreen();
    }

    /**
     * Method that receives a name, surname, email, specialty, and gender of the user that is registering
     * and sends a request message to the server so that the user is stored in the DB.
     */
    @Override
    public void registerDoctor(String name, String surname, String email, String specialty, String gender) {
        // First, we check if there is an existent connection between the patient and the server
        if(!ensureConnected()){
            return;
        }

        if (registeredUser == null || registeredUser.getUserID() == null) {
            JOptionPane.showMessageDialog(
                    appFrame,
                    "Missing registered user ID. Please complete Step 1 again.",
                    "Registration Error",
                    JOptionPane.ERROR_MESSAGE
            );
            showRegistrationAccountScreen();
            return;
        }

        Doctor doctor = new Doctor(registeredUser.getUserID(), name, surname, email, DoctorSpecialty.valueOf(specialty), Gender.valueOf(gender));

        // TODO call the method that adds a doctor to the database with the information received as parameter
        System.out.println("Registering Doctor from Patient Portal: " + doctor.getName() + " " + doctor.getSurname());
        JOptionPane.showMessageDialog(appFrame, "Doctor account created successfully!");
        showLoginScreen();
    }

    /**
     * Method used to update a patient's personal information.
      */
    @Override
    public void updatePatientData(String name, String surname, String email, String telephone, String dob) {
        // First, we check if there is an existent connection between the patient and the server
        if(!ensureConnected()){
            return;
        }
        // We change the fields of the patient locally
        loggedInPatient.setName(name);
        loggedInPatient.setSurname(surname);
        loggedInPatient.setEmail(email);
        loggedInPatient.setPhoneNumber(telephone);
        loggedInPatient.setDateOfBirth(LocalDate.parse(dob));

        // TODO CALL THE JDBC METHODS THAT UPDATE THE PATIENT'S DATA IN THE DB !!!
        /*
        Try-catch block that generates a message (jsonRequest), which is used to implement the appropriate method of
        NetworkService that returns an object of NetworkTask. This NetworkTask object is further used to check task
        completion.
        This block also instantiates Timer, in order to check every 50 milliseconds whether the task of, in this case,
        updating the patient's data, is finished or not and acts based on this.
         */
        try {
            // We create the serialize patient's data update JSON request
            // TODO IF WE HAVE THE ACCOUNT STATUS PASS BY PARAMETER AccountStatus.APPROVED because we want to retrieve all the approved doctors
            // bc the non approved doctors can't be shown to patients
            String jsonRequest = patientProtocol.serializeUpdatePatientData(loggedInPatient);
            // TODO CHANGE THE NAME OF THE METHOD BEING CALLED BELOW --> use the method of NetworkService that receives a single string as parameter
            // Start the background network task on NetworkService --> prevents overlapping requests
            NetworkTask task = networkService.submitSignsAndSymptomsQuestionnaire(jsonRequest);

            // We create a Timer object that will check task completion every 50 ms
            Timer timer = new Timer(50, new java.awt.event.ActionListener() {
                @Override
                public void actionPerformed(java.awt.event.ActionEvent e) {
                    // If the task is finished, we exit the method
                    if (!task.isFinished()) {
                        return;
                    }
                    // Stop polling (counting) once the task is done
                    ((Timer) e.getSource()).stop();

                    // If the task failed (transport / socket-level errors), we show a message and exit the method
                    if (task.getError() != null) {
                        JOptionPane.showMessageDialog(
                                appFrame,
                                "Error communicating with server: " + task.getError().getMessage(),
                                "Network Error",
                                JOptionPane.ERROR_MESSAGE
                        );
                        return;
                    }

                    // We retrieve a response form the server
                    try {
                        // The response is either "OK" or "ERROR"
                        String response = task.getResponseFromServer();
                        // We deserialize the response obtained from the server and store it in a String
                        // TODO MAKE SURE THAT THE METHOD CALLED BELOW RETURNS AN OBJECT OF DOCTOR
                        // TODO DO I NEED TO DESERIALIZE THE RESPONSE?? bc the response is already a string --> I think yes
                        String deserializedResponse = patientProtocol.deserializeUpdatePatientData(response);
                        // NOTE: local variables references from an inner class must be final or effectively final

                    } catch (IllegalArgumentException | IllegalStateException | com.google.gson.JsonParseException ex) {
                        JOptionPane.showMessageDialog(
                                appFrame,
                                "Update of patient's data failed: " + ex.getMessage(),
                                "Update Patient's Data Error",
                                JOptionPane.ERROR_MESSAGE
                        );
                    }
                }
            });
            timer.start();
        } catch (IllegalArgumentException | IllegalStateException ex) {
            JOptionPane.showMessageDialog(
                    appFrame,
                    ex.getMessage(),
                    "Update Patient's Data Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }

        JOptionPane.showMessageDialog(appFrame, "Account settings updated successfully!"); // success message

        // We call the method that shows the main panel
        showMainPanelPatient();
    }

    /**
     * These 2 functions are used to show the user the "My doctor" or "Find a doctor" panel.
      */
    @Override
    public void retrieveAvailableDoctorSearch(){
        // First, we check if there is an existent connection between the patient and the server
        if(!ensureConnected()){
            return;
        }
        /*
        Try-catch block that generates a message (jsonRequest), which is used to implement the appropriate method of
        NetworkService that returns an object of NetworkTask. This NetworkTask object is further used to check task
        completion.
        This block also instantiates Timer, in order to check every 50 milliseconds whether the task of, in this case,
        listing all the available doctors so a patient can choose one, is finished or not and acts based on this.
         */
        try {
            // We create the serialize retrieve available doctors list JSON request
            // TODO IF WE HAVE THE ACCOUNT STATUS PASS BY PARAMETER AccountStatus.APPROVED because we want to retrieve all the approved doctors
            // bc the non approved doctors can't be shown to patients
            String jsonRequest = patientProtocol.serializeGetDoctors();
            // TODO CHANGE THE NAME OF THE METHOD BEING CALLED BELOW --> use the method of NetworkService that receives a single string as parameter
            // Start the background network task on NetworkService --> prevents overlapping requests
            NetworkTask task = networkService.submitSignsAndSymptomsQuestionnaire(jsonRequest);

            // We create a Timer object that will check task completion every 50 ms
            Timer timer = new Timer(50, new java.awt.event.ActionListener() {
                @Override
                public void actionPerformed(java.awt.event.ActionEvent e) {
                    // If the task is finished, we exit the method
                    if (!task.isFinished()) {
                        return;
                    }
                    // Stop polling (counting) once the task is done
                    ((Timer) e.getSource()).stop();

                    // If the task failed (transport / socket-level errors), we show a message and exit the method
                    if (task.getError() != null) {
                        JOptionPane.showMessageDialog(
                                appFrame,
                                "Error communicating with server: " + task.getError().getMessage(),
                                "Network Error",
                                JOptionPane.ERROR_MESSAGE
                        );
                        return;
                    }

                    // We retrieve a response form the server
                    try {
                        String response = task.getResponseFromServer();
                        // We deserialize the response obtained from the server and store it in a String
                        // TODO MAKE SURE THAT THE METHOD CALLED BELOW RETURNS AN OBJECT OF DOCTOR
                        // TODO DO I NEED TO DESERIALIZE THE RESPONSE?? bc the response is already a string --> I think yes
                        List<Doctor> availableDoctors = patientProtocol.deserializeGetDoctors(response);
                        // NOTE: local variables references from an inner class must be final or effectively final

                        // We call the method that shows the panel that lists all the available doctors
                        showDoctorSearchPanel(availableDoctors);

                    } catch (IllegalArgumentException | IllegalStateException | com.google.gson.JsonParseException ex) {
                        JOptionPane.showMessageDialog(
                                appFrame,
                                "Retrieval of available doctors failed: " + ex.getMessage(),
                                "Retrieve Available Doctors Error",
                                JOptionPane.ERROR_MESSAGE
                        );
                    }
                }
            });
            timer.start();
        } catch (IllegalArgumentException | IllegalStateException ex) {
            JOptionPane.showMessageDialog(
                    appFrame,
                    ex.getMessage(),
                    "Retrieve Available Doctors Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }

        // TODO: DELETE THE LINES BELOW ONCE EVERYTHING WORKS JUST FINE
        // List<Doctor> availableDoctors = getAvailableDoctors();
//        List<Doctor> availableDoctors = new ArrayList<>();
//
//        // TODO: when we have set the JDBC function of getAvailableDoctors() remove the lines until the following TODO
//
//        // I use this constructor so that the doctors I am creating will be "available" and, therefore, shown to the patient
//        Doctor doctor1 = new Doctor(1, "Kate", "White", "katey@gmail.com", DoctorSpecialty.GENERAL_PRACTICE, Gender.FEMALE, AccountStatus.APPROVED);
//        Doctor doctor2 = new Doctor(2, "John", "Lopez", "johnny@gmail.com", DoctorSpecialty.NEUROLOGY, Gender.MALE, AccountStatus.APPROVED);
//        Doctor doctor3 = new Doctor(3, "Julian", "Alvarez", "laarana@gmail.com", DoctorSpecialty.PEDIATRICS, Gender.MALE, AccountStatus.APPROVED);
//        Doctor doctor4 = new Doctor(4, "Emiliano", "Martinez", "dibu@gmail.com", DoctorSpecialty.PSYCHIATRY, Gender.MALE, AccountStatus.APPROVED);
//        Doctor doctor5 = new Doctor(5, "Luciana", "Aymar", "lucha@gmail.com", DoctorSpecialty.GENERAL_PRACTICE, Gender.FEMALE, AccountStatus.APPROVED);
//
//        availableDoctors.add(doctor1);
//        availableDoctors.add(doctor2);
//        availableDoctors.add(doctor3);
//        availableDoctors.add(doctor4);
//        availableDoctors.add(doctor5);
//        // TODO remove above lines until here
//
//        showDoctorSearchPanel(availableDoctors);
    }

    /**
     * Method used to assign a doctor to a patient.
     * @param doctorID ID of the doctor the patient chose.
     */
    @Override
    public void assignDoctorToPatient(int doctorID){
        // First, we check if there is an existent connection between the patient and the server
        if(!ensureConnected()){
            return;
        }
        /*
        Try-catch block that generates a message (jsonRequest), which is used to implement the appropriate method of
        NetworkService that returns an object of NetworkTask. This NetworkTask object is further used to check task
        completion.
        This block also instantiates Timer, in order to check every 50 milliseconds whether the task of, in this case,
        assigning a selected Doctor to the logged in patient, is finished or not and acts based on this.
         */
        // TODO SEND REQUEST TO ASSIGN A DOCTOR and receive a response "OK" or "ERROR"
        try {
            // We create the serialize assign doctor to patient JSON request passing as parameter the ID of the logged-in patient and the ID of the chosen doctor
            String jsonRequest = patientProtocol.serializeChooseDoctor(loggedInPatient.getPatientID(), doctorID);
            // TODO CHANGE THE NAME OF THE METHOD BEING CALLED BELOW --> use the method of NetworkService that receives a single string as parameter
            // Start the background network task on NetworkService --> prevents overlapping requests
            NetworkTask task = networkService.submitSignsAndSymptomsQuestionnaire(jsonRequest);

            // We create a Timer object that will check task completion every 50 ms
            Timer timer = new Timer(50, new java.awt.event.ActionListener() {
                @Override
                public void actionPerformed(java.awt.event.ActionEvent e) {
                    // If the task is finished, we exit the method
                    if (!task.isFinished()) {
                        return;
                    }
                    // Stop polling (counting) once the task is done
                    ((Timer) e.getSource()).stop();

                    // If the task failed (transport / socket-level errors), we show a message and exit the method
                    if (task.getError() != null) {
                        JOptionPane.showMessageDialog(
                                appFrame,
                                "Error communicating with server: " + task.getError().getMessage(),
                                "Network Error",
                                JOptionPane.ERROR_MESSAGE
                        );
                        return;
                    }

                    // We retrieve a response form the server
                    try {
                        // The response is either "OK" or "ERROR"
                        String response = task.getResponseFromServer();
                        // We deserialize the response obtained from the server and store it in a String
                        // TODO MAKE SURE THAT THE METHOD CALLED BELOW RETURNS AN OBJECT OF DOCTOR
                        // TODO DO I NEED TO DESERIALIZE THE RESPONSE?? bc the response is already a string --> I think yes
                        boolean isDoctorChosenAssigned = patientProtocol.deserializeChooseDoctor(response);
                        // NOTE: local variables references from an inner class must be final or effectively final

                        showMainPanelPatient();

                    } catch (IllegalArgumentException | IllegalStateException | com.google.gson.JsonParseException ex) {
                        JOptionPane.showMessageDialog(
                                appFrame,
                                "Retrieval of assigned doctor failed: " + ex.getMessage(),
                                "Retrieve Assigned Doctor Error",
                                JOptionPane.ERROR_MESSAGE
                        );
                    }
                }
            });
            timer.start();
        } catch (IllegalArgumentException | IllegalStateException ex) {
            JOptionPane.showMessageDialog(
                    appFrame,
                    ex.getMessage(),
                    "Retrieve Assigned Doctor Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }

        loggedInPatient.setAssignedDoctorID(doctorID);
    }

    /**
     * Method that shows the data of the patient's assigned doctor.
     */

    @Override
    public void retrieveAssignedDoctorDetails(){
        // First, we check if there is an existent connection between the patient and the server
        if(!ensureConnected()){
            return;
        }

        /*
        Try-catch block that generates a message (jsonRequest), which is used to implement the appropriate method of
        NetworkService that returns an object of NetworkTask. This NetworkTask object is further used to check task
        completion.
        This block also instantiates Timer, in order to check every 50 milliseconds whether the task of, in this case,
        retrieving the assigned Doctor of a patient, is finished or not and acts based on this.
         */
        try {
            // We create the serialize retrieve asigned doctor JSON request passing as parameter the ID of the logged-in patient
            String jsonRequest = patientProtocol.serializeDoctor(loggedInPatient.getAssignedDoctorID());
            // TODO CHANGE THE NAME OF THE METHOD BEING CALLED BELOW --> use the method of NetworkService that receives a single string as parameter
            // Start the background network task on NetworkService --> prevents overlapping requests
            NetworkTask task = networkService.submitSignsAndSymptomsQuestionnaire(jsonRequest);

            // We create a Timer object that will check task completion every 50 ms
            Timer timer = new Timer(50, new java.awt.event.ActionListener() {
                @Override
                public void actionPerformed(java.awt.event.ActionEvent e) {
                    // If the task is finished, we exit the method
                    if (!task.isFinished()) {
                        return;
                    }
                    // Stop polling (counting) once the task is done
                    ((Timer) e.getSource()).stop();

                    // If the task failed (transport / socket-level errors), we show a message and exit the method
                    if (task.getError() != null) {
                        JOptionPane.showMessageDialog(
                                appFrame,
                                "Error communicating with server: " + task.getError().getMessage(),
                                "Network Error",
                                JOptionPane.ERROR_MESSAGE
                        );
                        return;
                    }

                    // We retrieve a response form the server
                    try {
                        String response = task.getResponseFromServer();
                        // We deserialize the response obtained from the server and store it in an object of Doctor
                        // TODO MAKE SURE THAT THE METHOD CALLED BELOW RETURNS AN OBJECT OF DOCTOR
                        Doctor assignedDoctor= patientProtocol.deserializeDoctor(response);
                        // NOTE: local variables references from an inner class must be final or effectively final

                        // We call the method that shows the panel that lists the personal information of the assigned doctor
                        showAssignedDoctorDetailsPanel(assignedDoctor);

                    } catch (IllegalArgumentException | IllegalStateException | com.google.gson.JsonParseException ex) {
                        JOptionPane.showMessageDialog(
                                appFrame,
                                "Retrieval of assigned doctor failed: " + ex.getMessage(),
                                "Retrieve Assigned Doctor Error",
                                JOptionPane.ERROR_MESSAGE
                        );
                    }
                }
            });
            timer.start();
        } catch (IllegalArgumentException | IllegalStateException ex) {
            JOptionPane.showMessageDialog(
                    appFrame,
                    ex.getMessage(),
                    "Retrieve Assigned Doctor Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }

        // TODO DELETE THE LINES BELOW WHEN EVERYTHING WORKS FINE
//        Doctor assignedDoc;
//        if(loggedInPatient.getAssignedDoctorID() == 1){
//            assignedDoc = new Doctor(1, "Kate", "White", "katey@gmail.com", DoctorSpecialty.GENERAL_PRACTICE, Gender.FEMALE, AccountStatus.APPROVED);
//        } else if(loggedInPatient.getAssignedDoctorID() == 2){
//            assignedDoc = new Doctor(2, "John", "Lopez", "johnny@gmail.com", DoctorSpecialty.NEUROLOGY, Gender.MALE, AccountStatus.APPROVED);
//        } else if(loggedInPatient.getAssignedDoctorID() == 3){
//            assignedDoc = new Doctor(3, "Julian", "Alvarez", "laarana@gmail.com", DoctorSpecialty.PEDIATRICS, Gender.MALE, AccountStatus.APPROVED);
//        } else if(loggedInPatient.getAssignedDoctorID() == 4){
//            assignedDoc = new Doctor(4, "Emiliano", "Martinez", "dibu@gmail.com", DoctorSpecialty.PSYCHIATRY, Gender.MALE, AccountStatus.APPROVED);
//        }else{
//            assignedDoc = new Doctor(5, "Luciana", "Aymar", "lucha@gmail.com", DoctorSpecialty.GENERAL_PRACTICE, Gender.FEMALE, AccountStatus.APPROVED);
//        }

//        showAssignedDoctorDetailsPanel(assignedDoc);
    }

    /**
     * Method that disconnects the client by closing the connection.
     */
    @Override
    public void disconnect(){
        // We close the TCP connection
        try {
            if (patientServerConnection != null) {
                patientServerConnection.close();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        loggedInPatient = null;
        mainPanelPatient = null; // we reset the main panel patient field so a different patient logging in later does not reuse the previous patient's panel instance
        showLoginScreen();
    }

    /**
     * Method that sends a signs and symptoms questionnaire to the server.
     * @param signsAndSymptomsQuestionnaire object of the class SignsAndSymptoms that represents a questionnaire.
     */
    @Override
    public void submitSignsAndSymptoms(SignsAndSymptoms signsAndSymptomsQuestionnaire){
        // First, we check if there is an existent connection between the patient and the server
        if(!ensureConnected()){
            return;
        }

        /*
        Try-catch block that generates a message (jsonRequest), which is used to implement the appropriate method of
        NetworkService that returns an object of NetworkTask. This NetworkTask object is further used to check task
        completion.
        This block also instantiates Timer, in order to check every 50 milliseconds whether the task of, in this case,
        submitting the questionnaire, is finished or not and acts based on this.
         */
        try {
            // We create the submit signs and symptoms JSON request
            String jsonRequest = patientProtocol.serializeSignsAndSymptoms(signsAndSymptomsQuestionnaire);
            // TODO CHANGE THE NAME OF THE METHOD BEING CALLED BELOW --> use the method of NetworkService that receives a single string as parameter
            // Start the background network task on NetworkService --> prevents overlapping requests
            NetworkTask task = networkService.submitSignsAndSymptomsQuestionnaire(jsonRequest);

            // We create a Timer object that will check task completion every 50 ms
            Timer timer = new Timer(50, new java.awt.event.ActionListener() {
                @Override
                public void actionPerformed(java.awt.event.ActionEvent e) {
                    // If the task is finished, we exit the method
                    if (!task.isFinished()) {
                        return;
                    }
                    // Stop polling (counting) once the task is done
                    ((Timer) e.getSource()).stop();

                    // If the task failed (transport / socket-level errors), we show a message and exit the method
                    if (task.getError() != null) {
                        JOptionPane.showMessageDialog(
                                appFrame,
                                "Error communicating with server: " + task.getError().getMessage(),
                                "Network Error",
                                JOptionPane.ERROR_MESSAGE
                        );
                        return;
                    }

                    // We retrieve a response form the server
                    try {
                        String response = task.getResponseFromServer();
                        // We deserialize the response obtained from the server and store it in a SignsAndSymptoms object
                        int signsAndSymptomsID = patientProtocol.deserializeSignsAndSymptoms(response);
                        // NOTE: local variables references from an inner class must be final or effectively final

                        signsAndSymptomsQuestionnaire.setSignsAndSymptomsID(signsAndSymptomsID);
                        // We call the method that shows the choose signal to monitor panel
                        showChooseSignalToMonitorScreen(signsAndSymptomsQuestionnaire);

                    } catch (IllegalArgumentException | IllegalStateException | com.google.gson.JsonParseException ex) {
                        JOptionPane.showMessageDialog(
                                appFrame,
                                "Submit signs and symptoms failed: " + ex.getMessage(),
                                "Submit Signs and Symptoms Error",
                                JOptionPane.ERROR_MESSAGE
                        );
                    }
                }
            });
            timer.start();
        } catch (IllegalArgumentException | IllegalStateException ex) {
            JOptionPane.showMessageDialog(
                    appFrame,
                    ex.getMessage(),
                    "Submit Signs and Symptoms Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }

        // TODO THIS LINES ABOVE ARE TEMPORARY --------- (replace them until the next TODO line)
//        // NOTE: this lines are being printed in the console, not displayed in the application
//        System.out.println("QUESTIONNAIRE RECEIVED");
//
//        System.out.println("Motor tics: " + signsAndSymptomsQuestionnaire.getHasMotorTics());
//        System.out.println("Vocal tics: " + signsAndSymptomsQuestionnaire.getHasVocalTics());
//        System.out.println("Tic severity: " + signsAndSymptomsQuestionnaire.getTicSeverityLevel());
//
//        System.out.println("Muscle tension: " + signsAndSymptomsQuestionnaire.getHasMuscleTension());
//        System.out.println("Premonitory urge: " + signsAndSymptomsQuestionnaire.getHasPremonitoryUrge());
//
//        System.out.println("Stress level: " + signsAndSymptomsQuestionnaire.getStressLevel());
//        System.out.println("Fatigue level: " + signsAndSymptomsQuestionnaire.getFatigueLevel());
//        System.out.println("Daily-life interference: " + signsAndSymptomsQuestionnaire.getDailyLifeInterferenceLevel());
//
//        // TODO ----------------------------------------
//        //  when client-server communication is implemented, replace the lines above with the logic that sends the questionnaire through a socket
//
//        // We redirect the flow to the screen where a user is asked to select what signal/s they want to measure
//        showChooseSignalToMonitorScreen(signsAndSymptomsQuestionnaire);
    }

    /**
     * Method that sends a request message to the server and retrieves all the MonitoringSession objects associated
     * to a patient.
     */
    @Override
    public void retrieveMedicalReports(){
        // First, we check if there is an existent connection between the patient and the server
        if(!ensureConnected()){
            return;
        }

        /*
        Try-catch block that generates a message (jsonRequest), which is used to implement the appropriate method of
        NetworkService that returns an object of NetworkTask. This NetworkTask object is further used to check task
        completion.
        This block also instantiates Timer, in order to check every 50 milliseconds whether the task of, in this case,
        retrieving the MonitoringSessions of a patient, is finished or not and acts based on this.
         */
        try {
            // We create the serialize monitoring session JSON request passing as parameter the ID of the logged-in patient
            String jsonRequest = patientProtocol.serializeGetMonitoringSessions(loggedInPatient.getPatientID());
            // TODO CHANGE THE NAME OF THE METHOD BEING CALLED BELOW --> use the method of NetworkService that receives a single string as parameter
            // Start the background network task on NetworkService --> prevents overlapping requests
            NetworkTask task = networkService.submitSignsAndSymptomsQuestionnaire(jsonRequest);

            // We create a Timer object that will check task completion every 50 ms
            Timer timer = new Timer(50, new java.awt.event.ActionListener() {
                @Override
                public void actionPerformed(java.awt.event.ActionEvent e) {
                    // If the task is finished, we exit the method
                    if (!task.isFinished()) {
                        return;
                    }
                    // Stop polling (counting) once the task is done
                    ((Timer) e.getSource()).stop();

                    // If the task failed (transport / socket-level errors), we show a message and exit the method
                    if (task.getError() != null) {
                        JOptionPane.showMessageDialog(
                                appFrame,
                                "Error communicating with server: " + task.getError().getMessage(),
                                "Network Error",
                                JOptionPane.ERROR_MESSAGE
                        );
                        return;
                    }

                    // We retrieve a response form the server
                    try {
                        String response = task.getResponseFromServer();
                        // We deserialize the response obtained from the server and store it in a list of MonitoringSession objects
                        // TODO MAKE SURE THAT THE METHOD CALLED BELOW RETURNS A LIST OF MONITORING SESSION OBJECTS
                        List<MonitoringSession> monitoringSessionsOfPatient= patientProtocol.deserializeGetMonitoringSessions(response);
                        // NOTE: local variables references from an inner class must be final or effectively final

                        // We call the method that shows the panel that lists all the monitoring sessions associated to the logged-in patient
                        showMedicalReportsPanel(monitoringSessionsOfPatient);

                    } catch (IllegalArgumentException | IllegalStateException | com.google.gson.JsonParseException ex) {
                        JOptionPane.showMessageDialog(
                                appFrame,
                                "Retrieval of monitoring sessions failed: " + ex.getMessage(),
                                "Retrieve Monitoring Sessions Error",
                                JOptionPane.ERROR_MESSAGE
                        );
                    }
                }
            });
            timer.start();
        } catch (IllegalArgumentException | IllegalStateException ex) {
            JOptionPane.showMessageDialog(
                    appFrame,
                    ex.getMessage(),
                    "Retrieve Monitoring Sessions Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }

        // TODO DELETE THE LINES BELOW ONCE EVERYTHING WORKS FINE!!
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




    // METHODS USED TO SHOW A PANEL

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
    }

    /**
     * Method that shows the user the main panel of the patient.
     */
    @Override
    public void showMainPanelPatient(){
        if(mainPanelPatient == null) {
            // We instantiate the MainPanelPatient and pass as parameter the retrieved Patient object and the PatientController
            mainPanelPatient = new MainPanelPatient(loggedInPatient, PatientController.this);
        } else{
            mainPanelPatient.refreshPatientData();
        }

        if (appFrame != null) {
            appFrame.addCard(mainPanelPatient, "PATIENT_MAIN_DASHBOARD");
            appFrame.showScreen("PATIENT_MAIN_DASHBOARD");
        }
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
     * Method used for showing the patient the list of available doctors out of which they can choose one.
     * @param availableDoctors list of Doctor objects.
     */
    @Override
    public void showDoctorSearchPanel(List<Doctor> availableDoctors){
        FindADoctorPanel findADoctorPanel = new FindADoctorPanel(availableDoctors, this);

        if(appFrame != null) {
            appFrame.addCard(findADoctorPanel, "FIND_DOCTOR");
            appFrame.showScreen("FIND_DOCTOR");
        }
    }

    /**
     * Method used for showing the patient the personal information of their assigned doctor.
     * @param assignedDoc Doctor object.
     */
    @Override
    public void showAssignedDoctorDetailsPanel(Doctor assignedDoc){
        MyDoctorPanel myDoctorPanel = new MyDoctorPanel(assignedDoc, this);

        if (appFrame != null) {
            appFrame.addCard(myDoctorPanel, "MY_DOCTOR");
            appFrame.showScreen("MY_DOCTOR");
        }
    }

    /**
     * Method used for showing the patient the notification center.
     */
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
     * Method that shows the panel of registering signs and symptoms.
     */
    @Override
    public void showRegisterSignsAndSymptomsPanel(){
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
     * Displays the screen where the patient is shown all the MonitoringSession objects associated to them.
     *
     * @param monitoringSessions list of MonitoringSession objects whose patientID coincides with the ID of the logged-in patient.
     */
    @Override
    public void showMedicalReportsPanel(List<MonitoringSession> monitoringSessions) {
        MedicalReportsPanel medicalReportsPanel = new MedicalReportsPanel(monitoringSessions, this);

        if (appFrame != null) {
            appFrame.addCard(medicalReportsPanel, "MEDICAL_REPORTS");
            appFrame.showScreen("MEDICAL_REPORTS");
        }
    }

    /**
     * Displays the screen where the patient selects which signal(s) to monitor (ECG, EMG, or BOTH) after submitting the signs and symptoms questionnaire.
     *
     * @param questionnaire the submitted SignsAndSymptoms questionnaire associated with the patient's current flow.
     */
    @Override
    public void showChooseSignalToMonitorScreen(SignsAndSymptoms questionnaire) {
        ChooseSignalToMonitorPanel chooseSignalPanel = new ChooseSignalToMonitorPanel(this, questionnaire);


        if (appFrame != null) {
            appFrame.addCard(chooseSignalPanel, "CHOOSE_SIGNAL_TO_MONITOR");
            appFrame.showScreen("CHOOSE_SIGNAL_TO_MONITOR");
        }
    }

    /**
     * Method used to show the patient the panel where they can start or cancel the monitoring.
     * @param signalMeasured SignalMeasured variable that contains the type of signal/s that will be measured.
     * @param questionnaire SignsAndSymptoms object that contains the questionnaire the user filled.
     */
    @Override
    public void showStartCancelMonitoringPanel(SignalMeasured signalMeasured, SignsAndSymptoms questionnaire){
        StartCancelMonitoringPanel startCancelMonitoringPanel = new StartCancelMonitoringPanel(loggedInPatient, signalMeasured,
                questionnaire, this, monitoringService, BITALINO_MAC_ADDRESS);

        if (appFrame != null) {
            appFrame.addCard(startCancelMonitoringPanel, "START_CANCEL_MONITORING_SESSION");
            appFrame.showScreen("START_CANCEL_MONITORING_SESSION");
        }
    }

//    @Override
//    public void handleCancelledMonitoring(){
//        // TODO SET THE STATE OF THE MONITORING TO CANCELLED
//    }
}