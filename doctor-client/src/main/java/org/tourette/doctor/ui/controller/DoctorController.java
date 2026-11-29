package org.tourette.doctor.ui.controller;

import org.tourette.doctor.exceptions.DoctorProtocolException;
import org.tourette.doctor.exceptions.RequestRejectedException;
import org.tourette.doctor.infrastructure.network.DoctorServerConnection;
import org.tourette.doctor.infrastructure.protocol.DoctorProtocol;
import org.tourette.doctor.model.Doctor;
import org.tourette.doctor.model.MonitoringSession;
import org.tourette.doctor.model.Patient;
import org.tourette.doctor.model.SignalRecording;
import org.tourette.doctor.model.SignsAndSymptoms;
import org.tourette.doctor.model.enums.DoctorSpecialty;
import org.tourette.doctor.model.enums.Gender;
import org.tourette.doctor.model.enums.SignalMeasured;
import org.tourette.doctor.ui.DoctorActions;
import org.tourette.doctor.ui.view.AppFrame;
import org.tourette.doctor.ui.view.DoctorRegistrationPersonalInfoPanel;
import org.tourette.doctor.ui.view.LoginPanel;
import org.tourette.doctor.ui.view.MainPanelDoctor;
import org.tourette.doctor.ui.view.RegistrationAccountPanel;
import org.tourette.doctor.ui.view.SignalChartDialog;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.net.ConnectException;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

/**
 * Controller of the doctor application (MVC): the views call the methods of DoctorActions, and this class talks to
 * the server (DoctorServerConnection + DoctorProtocol) and decides which screen is shown.
 * <p>
 * Threads (important for a GUI):
 * <ul>
 *     <li>Swing components can only be used on the Event Dispatch Thread (EDT).</li>
 *     <li>Network work must NOT run on the EDT, or the window freezes while it waits for the server.</li>
 * </ul>
 * So every request runs on ONE background thread ("doctor-network"), and its result is given back to the EDT with
 * SwingUtilities.invokeLater. Having only one network thread also keeps the requests in the order of the clicks,
 * which our request-response protocol needs (one answer for each request, on one connection).
 * <p>
 * Errors: {@link RequestRejectedException} (the server said ERROR) is shown as a warning and the doctor can try
 * again. A network or protocol error closes the connection and, if the doctor was logged in, goes back to the login
 * screen, because the connection is not reliable any more.
 */
public class DoctorController implements DoctorActions {

    // Names of the screens (cards of the AppFrame)
    public static final String LOGIN = "LOGIN";
    public static final String REGISTRATION_ACCOUNT = "REGISTRATION_ACCOUNT";
    public static final String REGISTRATION_PERSONAL = "REGISTRATION_PERSONAL";
    public static final String DASHBOARD = "DASHBOARD";

    private static final int MIN_PASSWORD_LENGTH = 8; // the same rule as the server

    private final DoctorProtocol doctorProtocol;
    private final String defaultServerAddress;

    /** The single background thread for all the network work (daemon: it never keeps the application alive) */
    private final ExecutorService networkThread = Executors.newSingleThreadExecutor(runnable -> {
        Thread thread = new Thread(runnable, "doctor-network");
        thread.setDaemon(true);
        return thread;
    });

    // Used only on the network thread
    private DoctorServerConnection connection;

    // Used only on the EDT
    private AppFrame appFrame;
    private MainPanelDoctor mainPanel;
    private Doctor loggedInDoctor;
    private Patient selectedPatient;
    private String lastServerAddress;
    private int runningTasks = 0;

    // Registration in two steps: the data of step 1 waits here until step 2
    private String registrationServerAddress;
    private String registrationUsername;
    private char[] registrationPassword;

    /** Results that need more than one object */
    private record LoginResult(Doctor doctor, List<Patient> patients) {
    }

    private record PatientRecords(Patient patient, List<SignsAndSymptoms> questionnaires,
                                  List<MonitoringSession> sessions) {
    }

    private record RefreshResult(List<Patient> patients, PatientRecords records) {
    }

    /** A piece of network work that runs on the network thread and can fail */
    @FunctionalInterface
    private interface NetworkTask<T> {
        T run() throws Exception;
    }

    /**
     * @param doctorProtocol       converts requests and answers
     * @param defaultServerAddress address written in the login screen at the start, for example "localhost"
     */
    public DoctorController(DoctorProtocol doctorProtocol, String defaultServerAddress) {
        this.doctorProtocol = doctorProtocol;
        this.defaultServerAddress = defaultServerAddress;
    }

    /** Creates the screens that exist from the start (the dashboard is created after the login) */
    public void setAppFrame(AppFrame appFrame) {
        this.appFrame = appFrame;
        appFrame.addCard(new LoginPanel(this, defaultServerAddress), LOGIN);
        appFrame.addCard(new RegistrationAccountPanel(this), REGISTRATION_ACCOUNT);
        appFrame.addCard(new DoctorRegistrationPersonalInfoPanel(this), REGISTRATION_PERSONAL);
    }

    // Navigation

    @Override
    public void showLoginScreen() {
        if (appFrame != null) {
            appFrame.showScreen(LOGIN);
        }
    }

    @Override
    public void showRegistrationAccountScreen() {
        if (appFrame != null) {
            appFrame.showScreen(REGISTRATION_ACCOUNT);
        }
    }

    // Login and registration

    @Override
    public void login(String serverAddress, String username, char[] password) {
        String passwordText = new String(password); // JSON needs a String; the char[] is cleared at once
        Arrays.fill(password, '\0');
        ServerAddress address;
        try {
            address = ServerAddress.parse(serverAddress);
        } catch (IllegalArgumentException e) {
            showWarning(e.getMessage());
            return;
        }
        lastServerAddress = address.toString();

        runInBackground(() -> {
            openConnection(address);
            Doctor doctor = doctorProtocol.fromJsonDoctorLogin(send(doctorProtocol.toJsonDoctorLogin(username.trim(), passwordText)));
            List<Patient> patients = doctorProtocol.fromJsonGetAssignedPatients(send(doctorProtocol.toJsonGetAssignedPatients()));
            return new LoginResult(doctor, patients);
        }, result -> {
            loggedInDoctor = result.doctor();
            selectedPatient = null;
            mainPanel = new MainPanelDoctor(result.doctor(), this);
            appFrame.addCard(mainPanel, DASHBOARD);
            appFrame.showScreen(DASHBOARD);
            mainPanel.showPatients(result.patients());
        });
    }

    @Override
    public void startRegistration(String serverAddress) {
        try {
            ServerAddress.parse(serverAddress); // only to check it now, before the doctor fills in the forms
        } catch (IllegalArgumentException e) {
            showWarning(e.getMessage());
            return;
        }
        registrationServerAddress = serverAddress;
        showRegistrationAccountScreen();
    }

    @Override
    public void continueRegistration(String username, char[] password, char[] repeatedPassword) {
        try {
            if (username == null || username.isBlank()) {
                showWarning("Please choose a username.");
                return;
            }
            if (password.length < MIN_PASSWORD_LENGTH) {
                showWarning("The password must have at least " + MIN_PASSWORD_LENGTH + " characters.");
                return;
            }
            if (!Arrays.equals(password, repeatedPassword)) {
                showWarning("The two passwords are different.");
                return;
            }
            clearRegistrationData();
            registrationUsername = username.trim();
            registrationPassword = password.clone(); // kept until step 2 sends it
            appFrame.showScreen(REGISTRATION_PERSONAL);
        } finally {
            Arrays.fill(password, '\0');
            Arrays.fill(repeatedPassword, '\0');
        }
    }

    @Override
    public void registerDoctor(String name, String surname, String email, String specialty, String gender) {
        if (registrationUsername == null || registrationPassword == null) {
            showRegistrationAccountScreen(); // step 1 was not done (or was already used)
            return;
        }
        if (email == null || email.isBlank()) {
            showWarning("Please write your email.");
            return;
        }
        ServerAddress address = ServerAddress.parse(registrationServerAddress == null ? defaultServerAddress
                : registrationServerAddress);
        lastServerAddress = address.toString();
        String request = doctorProtocol.toJsonDoctorRegistration(registrationUsername, new String(registrationPassword),
                name.trim(), surname.trim(), email.trim(), DoctorSpecialty.valueOf(specialty), Gender.valueOf(gender));

        runInBackground(() -> {
            // The registration uses its own short connection: nobody is logged in yet
            try (DoctorServerConnection registrationConnection = new DoctorServerConnection(address.host(), address.port())) {
                registrationConnection.connect();
                return doctorProtocol.fromJsonDoctorRegistration(registrationConnection.sendAndReceive(request));
            }
        }, doctorID -> {
            clearRegistrationData();
            JOptionPane.showMessageDialog(appFrame, "Your doctor account has been created (doctor ID " + doctorID + ").\n\n"
                            + "The administrator of the hospital must approve it before you can log in.",
                    "Registration sent", JOptionPane.INFORMATION_MESSAGE);
            showLoginScreen();
        });
    }

    @Override
    public void logout() {
        int answer = JOptionPane.showConfirmDialog(appFrame, "Do you want to log out?", "Log out", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) {
            return;
        }
        closeConnection();
        leaveDashboard();
    }

    @Override
    public void exitApplication() {
        if (loggedInDoctor != null) {
            int answer = JOptionPane.showConfirmDialog(appFrame, "Do you want to close TicTrack?", "Close",
                    JOptionPane.YES_NO_OPTION);
            if (answer != JOptionPane.YES_OPTION) {
                return;
            }
        }
        clearRegistrationData();
        closeConnection();
        networkThread.shutdown();
        try {
            networkThread.awaitTermination(2, TimeUnit.SECONDS); // let the network thread close the socket
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        appFrame.dispose();
        System.exit(0);
    }

    // Dashboard

    @Override
    public void refreshPatients() {
        Patient patient = selectedPatient;
        runInBackground(() -> {
            List<Patient> patients = doctorProtocol.fromJsonGetAssignedPatients(send(doctorProtocol.toJsonGetAssignedPatients()));
            PatientRecords records = null;
            if (patient != null && patients.stream().anyMatch(p -> p.getPatientID() == patient.getPatientID())) {
                records = downloadRecords(patient);
            }
            return new RefreshResult(patients, records);
        }, result -> {
            if (mainPanel == null) {
                return; // the doctor logged out in the meantime
            }
            mainPanel.showPatients(result.patients());
            if (result.records() != null && isSelected(result.records().patient())) {
                mainPanel.showPatientRecords(result.records().patient(), result.records().questionnaires(),
                        result.records().sessions());
            }
        });
    }

    @Override
    public void selectPatient(Patient patient) {
        selectedPatient = patient;
        runInBackground(() -> downloadRecords(patient), records -> {
            // If the doctor clicked another patient in the meantime, this old answer is not shown
            if (mainPanel != null && isSelected(records.patient())) {
                mainPanel.showPatientRecords(records.patient(), records.questionnaires(), records.sessions());
            }
        });
    }

    @Override
    public void showSignal(MonitoringSession session, SignalMeasured signal) {
        Patient patient = selectedPatient;
        runInBackground(() -> doctorProtocol.fromJsonGetMonitoringSignal(
                        send(doctorProtocol.toJsonGetMonitoringSignal(session.getMonitoringSessionID(), signal))),
                (SignalRecording recording) -> new SignalChartDialog(appFrame, patient, session, recording).setVisible(true));
    }

    @Override
    public void saveFeedback(MonitoringSession session, String feedback) {
        String text = (feedback == null) ? "" : feedback.trim();
        if (text.isEmpty()) {
            showWarning("Please write a comment first.");
            return;
        }
        if (text.length() > DoctorProtocol.MAX_FEEDBACK_LENGTH) {
            showWarning("The comment can have at most " + DoctorProtocol.MAX_FEEDBACK_LENGTH + " characters.");
            return;
        }
        Patient patient = selectedPatient;
        if (patient == null) {
            return; // the comment box is only visible when a patient is selected
        }
        runInBackground(() -> {
            doctorProtocol.fromJsonSubmitFeedback(send(doctorProtocol.toJsonSubmitFeedback(session.getMonitoringSessionID(), text)));
            // Download again, so the table and the "to review" counters show the saved comment
            List<Patient> patients = doctorProtocol.fromJsonGetAssignedPatients(send(doctorProtocol.toJsonGetAssignedPatients()));
            return new RefreshResult(patients, downloadRecords(patient));
        }, result -> {
            if (mainPanel == null) {
                return;
            }
            mainPanel.showPatients(result.patients());
            if (isSelected(patient)) {
                mainPanel.showPatientRecords(patient, result.records().questionnaires(), result.records().sessions());
            }
            JOptionPane.showMessageDialog(appFrame, "The comment has been saved.", "Comment saved",
                    JOptionPane.INFORMATION_MESSAGE);
        });
    }

    // Network helpers (they run on the network thread)

    /** Opens a new connection to the server (a previous one is closed first) */
    private void openConnection(ServerAddress address) throws IOException {
        if (connection != null) {
            connection.close();
        }
        connection = new DoctorServerConnection(address.host(), address.port());
        connection.connect();
    }

    /** Sends one request on the open connection and returns the answer */
    private String send(String request) throws IOException {
        if (connection == null || !connection.isConnected()) {
            throw new IOException("Not connected to the hospital server");
        }
        return connection.sendAndReceive(request);
    }

    private PatientRecords downloadRecords(Patient patient) throws Exception {
        List<SignsAndSymptoms> questionnaires = doctorProtocol.fromJsonGetPatientSignsAndSymptoms(
                send(doctorProtocol.toJsonGetPatientSignsAndSymptoms(patient.getPatientID())));
        List<MonitoringSession> sessions = doctorProtocol.fromJsonGetPatientMonitoringSessions(
                send(doctorProtocol.toJsonGetPatientMonitoringSessions(patient.getPatientID())));
        return new PatientRecords(patient, questionnaires, sessions);
    }

    /** Closes the connection on the network thread (after the requests that are already waiting) */
    private void closeConnection() {
        networkThread.execute(() -> {
            if (connection != null) {
                connection.close();
                connection = null;
            }
        });
    }

    // Background work and errors (they run on the EDT)

    /**
     * Runs a task on the network thread. When it finishes, onSuccess runs on the EDT with the result; if it fails,
     * the error is shown to the doctor.
     */
    private <T> void runInBackground(NetworkTask<T> task, Consumer<T> onSuccess) {
        setBusy(true);
        networkThread.execute(() -> {
            try {
                T result = task.run();
                SwingUtilities.invokeLater(() -> {
                    setBusy(false);
                    onSuccess.accept(result);
                });
            } catch (Exception e) {
                SwingUtilities.invokeLater(() -> {
                    setBusy(false);
                    handleError(e);
                });
            }
        });
    }

    /** Turns any problem into a clear message for the doctor */
    private void handleError(Exception e) {
        if (e instanceof RequestRejectedException) {
            // The server answered ERROR: the connection is fine, the doctor can correct the data and try again.
            // Before the login there is no reason to keep the connection open
            if (loggedInDoctor == null) {
                closeConnection();
            }
            showWarning(e.getMessage());
            return;
        }

        String message;
        if (e instanceof ConnectException) {
            message = "Cannot connect to the hospital server at " + lastServerAddress + ".\n"
                    + "Check the address and that the server is running.";
        } else if (e instanceof UnknownHostException) {
            message = "The server address " + lastServerAddress + " was not found. Please check it.";
        } else if (e instanceof SocketTimeoutException) {
            message = "The hospital server did not answer in time.";
        } else if (e instanceof DoctorProtocolException) {
            message = "The server sent an answer that this application does not understand:\n" + e.getMessage();
        } else if (e instanceof IOException) {
            message = "The connection with the hospital server was lost:\n" + e.getMessage();
        } else {
            message = "Unexpected error: " + e;
            e.printStackTrace();
        }

        closeConnection(); // after a network or protocol error the connection is not reliable any more
        if (loggedInDoctor != null) {
            leaveDashboard();
            message += "\n\nPlease log in again.";
        }
        JOptionPane.showMessageDialog(appFrame, message, "TicTrack", JOptionPane.ERROR_MESSAGE);
    }

    /** Removes the dashboard and the data of the doctor from the window and shows the login screen */
    private void leaveDashboard() {
        loggedInDoctor = null;
        selectedPatient = null;
        if (mainPanel != null) {
            appFrame.removeCard(mainPanel);
            mainPanel = null;
        }
        showLoginScreen();
    }

    private boolean isSelected(Patient patient) {
        return patient != null && selectedPatient != null && selectedPatient.getPatientID() == patient.getPatientID();
    }

    /** Wait cursor and "Loading..." while the network thread is working */
    private void setBusy(boolean busy) {
        runningTasks = Math.max(0, runningTasks + (busy ? 1 : -1));
        boolean working = runningTasks > 0;
        if (appFrame != null) {
            appFrame.setCursor(working ? Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR) : Cursor.getDefaultCursor());
        }
        if (mainPanel != null) {
            mainPanel.setBusy(working);
        }
    }

    private void showWarning(String message) {
        JOptionPane.showMessageDialog(appFrame, message, "TicTrack", JOptionPane.WARNING_MESSAGE);
    }

    private void clearRegistrationData() {
        if (registrationPassword != null) {
            Arrays.fill(registrationPassword, '\0'); // we do not keep the password in memory longer than needed
        }
        registrationPassword = null;
        registrationUsername = null;
    }

    /**
     * Address typed in the login screen: "host" or "host:port". Without a port, the default port 9000 is used.
     */
    record ServerAddress(String host, int port) {

        static ServerAddress parse(String text) {
            if (text == null || text.isBlank()) {
                throw new IllegalArgumentException("Please write the address of the hospital server (for example localhost).");
            }
            String value = text.trim();
            int colon = value.lastIndexOf(':');
            if (colon < 0) {
                return new ServerAddress(value, DoctorServerConnection.DEFAULT_PORT);
            }
            String host = value.substring(0, colon).trim();
            try {
                int port = Integer.parseInt(value.substring(colon + 1).trim());
                if (!host.isEmpty() && port >= 1 && port <= 65535) {
                    return new ServerAddress(host, port);
                }
            } catch (NumberFormatException e) {
                // the message below explains the format
            }
            throw new IllegalArgumentException("The server address must be like 192.168.1.20 or 192.168.1.20:9000.");
        }

        @Override
        public String toString() {
            return host + ":" + port;
        }
    }
}