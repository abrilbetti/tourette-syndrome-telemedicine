package patient.ui.controller;

import patient.exceptions.InvalidInputException;
import patient.infrastructure.protocol.PatientProtocolException;
import patient.model.*;
import patient.model.enums.Gender;
import patient.model.enums.SignalMeasured;
import patient.infrastructure.network.PatientServerConnection;
import patient.infrastructure.protocol.PatientProtocol;
import patient.service.MonitoringService;
import patient.service.NetworkService;
import patient.service.NetworkTask;
import patient.service.PDFReportGenerator;
import patient.ui.PatientActions;
import patient.ui.view.AppFrame;
import patient.ui.view.*;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Implements all the actions that a patient can perform, coordinates services and controls navigation.
 */
public class PatientController implements PatientActions {
    private AppFrame appFrame;

    private Patient loggedInPatient;
    private User registeredUser;

    private PatientMainPanel patientMainPanel;

    private List<SignsAndSymptoms> questionnaires = new ArrayList<>(); // TODO delete this since it is only used for the mocking trial
    private MonitoringService monitoringService; // TODO SEE HOW DO I INITIALISE MONITORING SERVICE AND WHERE

    // TODO CHECK WHERE SHOULD WE INCLUDE THIS MAC ADDRESS
    private static final String BITALINO_MAC_ADDRESS = "98:D3:41:FD:4E:E8";

    private final PatientServerConnection patientServerConnection;
    private final NetworkService networkService; // final because the reference to the object does not change. However,
    //its internal attributes can change each time a new network operation has been started
    private final PatientProtocol patientProtocol;

    /**
     * Constructor of PatientController that receives an object of PatientServerConnection and creates both
     * an object of NetworkService and an instance of PatientProtocol.
     * @param patientServerConnection object of PatientServerConnection.
     */
    public PatientController(PatientServerConnection patientServerConnection) {
        this.patientServerConnection = Objects.requireNonNull(patientServerConnection, "The server connection cannot be null");
        this.patientProtocol = new PatientProtocol();
        this.networkService = new NetworkService(patientServerConnection, patientProtocol);
        //this.monitoringService = new MonitoringService();
        // TODO INITIALIZE MONITORING SERVICE

//        try {
//            patientServerConnection.connect();
//        } catch (IOException e) {
//            throw new RuntimeException(e);
//        }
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
        if(patientServerConnection.isConnected()){
            return true;
        }
        try{
            patientServerConnection.connect();
            return true;
        } catch (IOException e) {
            JOptionPane.showMessageDialog(appFrame,
                    "Unable to connect to the hospital server. Please verify that the server is running.",
                    "Connection Error",
                    JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Method that handles an unexpected violation of the communication protocol by informing the patient and reporting
     * the exception information for debugging purposes.
     * @param exception detected protocol exception
     */
    private void handleProtocolException(PatientProtocolException exception){
        JOptionPane.showMessageDialog(appFrame,"An invalid response was received from the server",
                "Protocol Error", JOptionPane.ERROR_MESSAGE);
        System.err.println("Protocol error type: " + exception.getErrorType());
        exception.printStackTrace();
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
            String jsonRequest = patientProtocol.toJsonLogin(username, password);

            // Start the background network task on NetworkService --> prevents overlapping requests
            NetworkTask task = networkService.submitSingleMessage(jsonRequest);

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
                        String response = task.getRawResponseFromServer();
                        // We deserialize the response obtained from the server and store it in a Patient object
                        loggedInPatient = patientProtocol.fromJsonLogin(response);

                        // We display the patient's dashboard after successful login
                        showPatientMainPanel();
                    } catch (PatientProtocolException ex) {
                        handleProtocolException(ex);
                    } catch (IllegalArgumentException | IllegalStateException ex) {
                        JOptionPane.showMessageDialog(appFrame, "Login failed: " + ex.getMessage(),
                                "Login Error", JOptionPane.ERROR_MESSAGE);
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

    /**
     * Method that registers a new user account in the hospital server.
     * Once the server confirms the registration, the assigned user ID is stored locally and the patient is redirected to the
     * personal information registration panel.
     * @param user user account to be registered
     */
    @Override
    public void registerUser(User user) {
        // Guard clauses
        Objects.requireNonNull(user, "The user cannot be null");

        // Ensure there is an existent connection between the patient and the server
        if(!ensureConnected()){
            return;
        }

        /*
        Try-catch block that generates a message (jsonRequest), which is used to implement the appropriate method of
        NetworkService that returns an object of NetworkTask. This NetworkTask object is further used to check task
        completion.
        This block also instantiates Timer, in order to check every 50 milliseconds whether the task of, in this case,
        registering the user, is finished or not and acts based on this.
         */
        try {
            // Create the registration request
            String jsonRequest = patientProtocol.toJsonUserRegistration(user);

            // Start the background network operation on NetworkService --> prevents overlapping requests
            NetworkTask task = networkService.submitSingleMessage(jsonRequest);

            // We create a Timer object that will check task completion every 50 ms
            Timer timer = new Timer(50, new java.awt.event.ActionListener() {
                @Override
                public void actionPerformed(java.awt.event.ActionEvent e) {
                    // Continue polling while the task is running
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


                    try {
                        // Retrieve and validate the server's response (the assigned user ID)
                        String response = task.getRawResponseFromServer();
                        int userID = patientProtocol.fromJsonUserRegistration(response);
                        // NOTE: local variables references from an inner class must be final or effectively final

                        // Assign the ID generated by the database
                        user.setUserID(userID);

                        // Store the successfully registered user
                        registeredUser = user;

                        // Inform the user of the successful operation
                        JOptionPane.showMessageDialog(
                                appFrame,
                                "User account created successfully. "
                                        + "Please complete your personal information.",
                                "Registration Step 1 Complete",
                                JOptionPane.INFORMATION_MESSAGE);

                        // Continue to the second registration step
                        showRegisterPersonalInfoPatientPanel();

                    } catch (PatientProtocolException ex) {
                        handleProtocolException(ex);
                    }
                    catch (IllegalArgumentException | IllegalStateException ex) {
                        JOptionPane.showMessageDialog(appFrame, "User's registration data failed: " + ex.getMessage(),
                                "User's Registration Error", JOptionPane.ERROR_MESSAGE);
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
        // If the registration was unsuccessful, the patient remains in the account registration panel so that
        // he/she can correct their credentials and try again
    }

    /**
     * Method that registers the personal information of a previously registered user.
     * The patient profile is associated with the user ID generated during the first registration step.
     * Once the server confirms the registration, the application navigates back to the login panel.
     * @param name patient's name
     * @param surname patient's surname
     * @param gender patient's gender
     * @param email patient's email address
     * @param phone patient's phone number
     * @param dob patient's date of birth in YYYY-MM-DD format
     * @throws InvalidInputException if the patient information is invalid
     */
    @Override
    public void registerPatient(String name, String surname, String gender, String email, String phone, String dob) throws InvalidInputException {
        // Ensure that the first registration step has been completed
        if (registeredUser == null || registeredUser.getUserID() == null || registeredUser.getUserID() <=0) {
            JOptionPane.showMessageDialog(appFrame,
                    "You must complete the first registration step.",
                    "Registration Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Ensure that the server connection is available
        if (!ensureConnected()) {
            return;
        }
        try {
            // Create the patient using the previously assigned user ID
            Patient patient = new Patient(registeredUser.getUserID(), name, surname, email, LocalDate.parse(dob), phone, Gender.valueOf(gender));

            // Generate the registration request
            String jsonRequest = patientProtocol.toJsonClientRegistration(patient);

            // Start the background network operation
            NetworkTask task = networkService.submitSingleMessage(jsonRequest);

            // Check the completion of the network task
            Timer timer = new Timer(50, new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {

                    if (!task.isFinished()) {
                        return;
                    }

                    ((Timer) e.getSource()).stop();

                    // Check for network errors
                    if (task.getError() != null) {
                        JOptionPane.showMessageDialog(appFrame,
                                "Error communicating with server: " + task.getError().getMessage(),
                                "Network Error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }

                    try {
                        // Retrieve and validate the server response
                        String response = task.getRawResponseFromServer();
                        boolean successfulRequest = patientProtocol.fromJsonClientRegistration(response);

                        if (successfulRequest) {
                            // Registration has been completed successfully
                            registeredUser = null;

                            JOptionPane.showMessageDialog(appFrame,
                                    "Registration completed successfully. You can now log in.",
                                    "Registration Complete",
                                    JOptionPane.INFORMATION_MESSAGE);

                            // Navigate to the login panel
                            showLoginPanel();
                        } else {
                            JOptionPane.showMessageDialog(appFrame, "Unable to register your personal information. Please try again.",
                                    "Registration Error",
                                    JOptionPane.ERROR_MESSAGE);
                        }

                    } catch (PatientProtocolException ex) {
                        handleProtocolException(ex);

                    } catch (IllegalArgumentException | IllegalStateException ex) {
                        JOptionPane.showMessageDialog(appFrame,
                                "Registration failed: " + ex.getMessage(),
                                "Registration Error",
                                JOptionPane.ERROR_MESSAGE);
                    }
                }
            });

            timer.start();

        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(appFrame,
                    "Invalid date of birth. Please use YYYY-MM-DD.",
                    "Validation Error",
                    JOptionPane.WARNING_MESSAGE);

        } catch (IllegalArgumentException | IllegalStateException ex) {
            JOptionPane.showMessageDialog(appFrame, ex.getMessage(),
                    "Registration Error",
                    JOptionPane.ERROR_MESSAGE);
        }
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

        /*
        Try-catch block that generates a message (jsonRequest), which is used to implement the appropriate method of
        NetworkService that returns an object of NetworkTask. This NetworkTask object is further used to check task
        completion.
        This block also instantiates Timer, in order to check every 50 milliseconds whether the task of, in this case,
        updating the patient's data, is finished or not and acts based on this.
         */
        try {
            // We create the serialize patient's data update JSON request
            String jsonRequest = patientProtocol.toJsonUpdatePatientInfo(loggedInPatient);

            // Start the background network task on NetworkService --> prevents overlapping requests
            NetworkTask task = networkService.submitSingleMessage(jsonRequest);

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
                        String response = task.getRawResponseFromServer();
                        // We deserialize the response obtained from the server and store it in a String

                        boolean deserializedResponse = patientProtocol.fromJsonUpdatePatientInfo(response);
                        // NOTE: local variables references from an inner class must be final or effectively final

                        if (deserializedResponse) {
                            JOptionPane.showMessageDialog(
                                    appFrame,
                                    "Patient's data updated successfully!",
                                    "Patient Update Complete",
                                    JOptionPane.INFORMATION_MESSAGE
                            );
                            registeredUser = null; // clear step-1 state (the User object) once registration completes
                            showLoginPanel();
                        } else {
                            JOptionPane.showMessageDialog(
                                    appFrame,
                                    "Could not complete patient's data update. Please check your details and try again.",
                                    "Patient's Data Update Error",
                                    JOptionPane.ERROR_MESSAGE
                            );
                        }

                    } catch (PatientProtocolException ex) {
                        handleProtocolException(ex);
                    } catch (IllegalArgumentException | IllegalStateException ex) {
                        JOptionPane.showMessageDialog(appFrame, "Update of patient's data failed: " + ex.getMessage(),
                                "Update Patient's Data Error", JOptionPane.ERROR_MESSAGE);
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
        showPatientMainPanel();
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
            String jsonRequest = patientProtocol.toJsonGetDoctors();

            // Start the background network task on NetworkService --> prevents overlapping requests
            NetworkTask task = networkService.submitSingleMessage(jsonRequest);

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
                        String response = task.getRawResponseFromServer();
                        // We deserialize the response obtained from the server and store it in a String

                        List<Doctor> availableDoctors = patientProtocol.fromJsonGetDoctors(response);
                        // NOTE: local variables references from an inner class must be final or effectively final

                        // We call the method that shows the panel that lists all the available doctors
                        showDoctorSearchPanel(availableDoctors);

                    } catch (PatientProtocolException ex) {
                        handleProtocolException(ex);
                    } catch (IllegalArgumentException | IllegalStateException ex) {
                        JOptionPane.showMessageDialog(appFrame,
                                "Retrieval of available doctors failed: " + ex.getMessage(),
                                "Retrieve Available Doctors Error", JOptionPane.ERROR_MESSAGE);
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
        try {
            // We create the serialize assign doctor to patient JSON request passing as parameter the ID of the logged-in patient and the ID of the chosen doctor
            String jsonRequest = patientProtocol.toJsonChooseDoctor(loggedInPatient.getPatientID(), doctorID);

            // Start the background network task on NetworkService --> prevents overlapping requests
            NetworkTask task = networkService.submitSingleMessage(jsonRequest);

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
                        String response = task.getRawResponseFromServer();

                        // We deserialize the response obtained from the server and store it in a String
                        boolean isDoctorChosenAssigned = patientProtocol.fromJsonChooseDoctor(response);
                        // NOTE: local variables references from an inner class must be final or effectively final
                        if (isDoctorChosenAssigned) {
                            JOptionPane.showMessageDialog(
                                    appFrame,
                                    "Doctor successfully assigned!",
                                    "Doctor Assignation Complete",
                                    JOptionPane.INFORMATION_MESSAGE
                            );
                            registeredUser = null; // clear step-1 state (the User object) once registration completes
                            showLoginPanel();
                        } else {
                            JOptionPane.showMessageDialog(
                                    appFrame,
                                    "Could not complete doctor assignation. Please try again.",
                                    "Doctor's Assignation Error",
                                    JOptionPane.ERROR_MESSAGE
                            );
                        }
                        showPatientMainPanel();

                    } catch (PatientProtocolException ex) {
                        handleProtocolException(ex);
                    }
                    catch (IllegalArgumentException | IllegalStateException ex) {
                        JOptionPane.showMessageDialog(appFrame, "Retrieval of assigned doctor failed: " + ex.getMessage(),
                                "Retrieve Assigned Doctor Error", JOptionPane.ERROR_MESSAGE);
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
//        // First, we check if there is an existent connection between the patient and the server
//        if(!ensureConnected()){
//            return;
//        }
//
//        /*
//        Try-catch block that generates a message (jsonRequest), which is used to implement the appropriate method of
//        NetworkService that returns an object of NetworkTask. This NetworkTask object is further used to check task
//        completion.
//        This block also instantiates Timer, in order to check every 50 milliseconds whether the task of, in this case,
//        retrieving the assigned Doctor of a patient, is finished or not and acts based on this.
//         */
//        try {
//            // We create the serialize retrieve asigned doctor JSON request passing as parameter the ID of the logged-in patient
//            String jsonRequest = patientProtocol.serializeDoctor(loggedInPatient.getAssignedDoctorID());
//            // Start the background network task on NetworkService --> prevents overlapping requests
//            NetworkTask task = networkService.submitSingleMessage(jsonRequest);
//
//            // We create a Timer object that will check task completion every 50 ms
//            Timer timer = new Timer(50, new java.awt.event.ActionListener() {
//                @Override
//                public void actionPerformed(java.awt.event.ActionEvent e) {
//                    // If the task is finished, we exit the method
//                    if (!task.isFinished()) {
//                        return;
//                    }
//                    // Stop polling (counting) once the task is done
//                    ((Timer) e.getSource()).stop();
//
//                    // If the task failed (transport / socket-level errors), we show a message and exit the method
//                    if (task.getError() != null) {
//                        JOptionPane.showMessageDialog(
//                                appFrame,
//                                "Error communicating with server: " + task.getError().getMessage(),
//                                "Network Error",
//                                JOptionPane.ERROR_MESSAGE
//                        );
//                        return;
//                    }
//
//                    // We retrieve a response form the server
//                    try {
//                        String response = task.getResponseFromServer();

//                        // We deserialize the response obtained from the server and store it in an object of Doctor
//                        Doctor assignedDoctor= patientProtocol.deserializeDoctor(response);
//                        // NOTE: local variables references from an inner class must be final or effectively final
//
//                        // We call the method that shows the panel that lists the personal information of the assigned doctor
//                        showAssignedDoctorDetailsPanel(assignedDoctor);
//
//                    } catch (IllegalArgumentException | IllegalStateException | com.google.gson.JsonParseException ex) {
//                        JOptionPane.showMessageDialog(
//                                appFrame,
//                                "Retrieval of assigned doctor failed: " + ex.getMessage(),
//                                "Retrieve Assigned Doctor Error",
//                                JOptionPane.ERROR_MESSAGE
//                        );
//                    }
//                }
//            });
//            timer.start();
//        } catch (IllegalArgumentException | IllegalStateException ex) {
//            JOptionPane.showMessageDialog(
//                    appFrame,
//                    ex.getMessage(),
//                    "Retrieve Assigned Doctor Error",
//                    JOptionPane.ERROR_MESSAGE
//            );
//        }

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
        patientMainPanel = null; // we reset the main panel patient field so a different patient logging in later does not reuse the previous patient's panel instance
        showLoginPanel();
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
            String jsonRequest = patientProtocol.toJsonSignsAndSymptoms(signsAndSymptomsQuestionnaire);

            // Start the background network task on NetworkService --> prevents overlapping requests
            NetworkTask task = networkService.submitSingleMessage(jsonRequest);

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
                        String response = task.getRawResponseFromServer();
                        // We deserialize the response obtained from the server and store it in a SignsAndSymptoms object
                        int signsAndSymptomsID = patientProtocol.fromJsonSignsAndSymptoms(response);
                        // NOTE: local variables references from an inner class must be final or effectively final

                        signsAndSymptomsQuestionnaire.setSignsAndSymptomsID(signsAndSymptomsID);
                        // We call the method that shows the choose signal to monitor panel
                        showChooseSignalToMonitorPanel(signsAndSymptomsQuestionnaire);

                    } catch (PatientProtocolException ex) {
                        handleProtocolException(ex);
                    } catch (IllegalArgumentException | IllegalStateException ex) {
                        JOptionPane.showMessageDialog(appFrame, "Submit signs and symptoms failed: " + ex.getMessage(),
                                "Submit Signs and Symptoms Error", JOptionPane.ERROR_MESSAGE);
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
        // TODO HERE WE SHOULD ALSO USE THE SERIALIZE AND DESERIALIZE SIGNS AND SYMPTOMS METHODS FROM PATIENT PROTOCOL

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
            String jsonRequest = patientProtocol.toJsonGetMonitoringSessions(loggedInPatient.getPatientID());

            // Start the background network task on NetworkService --> prevents overlapping requests
            NetworkTask task = networkService.submitSingleMessage(jsonRequest);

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
                        String response = task.getRawResponseFromServer();

                        // We deserialize the response obtained from the server and store it in a list of MonitoringSession objects
                        List<MonitoringSession> monitoringSessionsOfPatient= patientProtocol.fromJsonGetMonitoringSessions(response);
                        // NOTE: local variables references from an inner class must be final or effectively final

                        // We call the method that shows the panel that lists all the monitoring sessions associated to the logged-in patient
                        showMedicalReportsPanel(monitoringSessionsOfPatient);

                    } catch (PatientProtocolException ex) {
                        handleProtocolException(ex);
                    }
                    catch (IllegalArgumentException | IllegalStateException ex) {
                        JOptionPane.showMessageDialog(appFrame, "Retrieval of monitoring sessions failed: " + ex.getMessage(),
                                "Retrieve Monitoring Sessions Error", JOptionPane.ERROR_MESSAGE);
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
    public void showLoginPanel(){
        LoginPanel loginPanel = new LoginPanel(this);

        if (appFrame != null) {
            appFrame.addCard(loginPanel, "LOGIN");
            appFrame.showScreen("LOGIN");
        }
    }

    /**
     * Method that switches the screen to the first step of the registration (the account registration step)
     */
    @Override
    public void showRegistrationAccountPanel(){
        RegistrationAccountPanel registrationAccountPanel = new RegistrationAccountPanel(this);

        if (appFrame != null) {
            appFrame.addCard(registrationAccountPanel, "REGISTRATION_ACCOUNT");
            appFrame.showScreen("REGISTRATION_ACCOUNT");
        }
    }

    @Override
    public void showRegisterPersonalInfoPatientPanel(){
        PatientRegistrationPersonalInfoPanel registrationPersonalInfoPanel = new PatientRegistrationPersonalInfoPanel(this);

        if (appFrame != null) {
            appFrame.addCard(registrationPersonalInfoPanel, "REGISTRATION_PERSONAL_PATIENT");
            appFrame.showScreen("REGISTRATION_PERSONAL_PATIENT");
        }
    }


    /**
     * Method that switches screens to show the one where a user can recover/change their password.
     */
    @Override
    public void showPasswordUpdatePanel(String username, String newPassword){
        PasswordUpdatePanel passwordUpdatePanel = new PasswordUpdatePanel(this);

        if (appFrame != null) {
            appFrame.addCard(passwordUpdatePanel, "UPDATE_PASSWORD");
            appFrame.showScreen("UPDATE_PASSWORD");
        }
    }

    /**
     * Method that shows the user the main panel of the patient.
     */
    @Override
    public void showPatientMainPanel(){
        if(patientMainPanel == null) {
            // We instantiate the MainPanelPatient and pass as parameter the retrieved Patient object and the PatientController
            patientMainPanel = new PatientMainPanel(loggedInPatient, PatientController.this);
        } else{
            patientMainPanel.refreshPatientData();
        }

        if (appFrame != null) {
            appFrame.addCard(patientMainPanel, "PATIENT_MAIN_DASHBOARD");
            appFrame.showScreen("PATIENT_MAIN_DASHBOARD");
        }
    }

    /**
     * Method used for showing the patient the settings panel (where they can change their personal data)
     */
    @Override
    public void showAccountSettingsPanel(){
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
    public void showChooseSignalToMonitorPanel(SignsAndSymptoms questionnaire) {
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