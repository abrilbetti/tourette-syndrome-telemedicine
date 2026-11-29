package org.tourette.doctor.ui;

import org.tourette.doctor.model.MonitoringSession;
import org.tourette.doctor.model.Patient;
import org.tourette.doctor.model.enums.SignalMeasured;

/**
 * Interface that lists every action the doctor's GUI can trigger
 */
public interface DoctorActions {

    // Navigation between screens

    void showLoginScreen();

    void showRegistrationAccountScreen();

    // Login and registration

    /**
     * Connects to the server and logs in.
     * @param serverAddress address of the server, for example "localhost", "192.168.1.20" or "192.168.1.20:9000"
     * @param username      username of the doctor
     * @param password      typed password (the array is cleared after use)
     */
    void login(String serverAddress, String username, char[] password);

    /** Step 0 of the registration: remembers the server address of the login screen and opens step 1 */
    void startRegistration(String serverAddress);

    /** Step 1 of the registration: username and password (typed twice). Opens step 2 if they are valid */
    void continueRegistration(String username, char[] password, char[] repeatedPassword);

    /** Step 2 of the registration: the personal data. Sends the whole registration to the server */
    void registerDoctor(String name, String surname, String email, String specialty, String gender);

    void logout();

    /** Closes the connection and the application (window close button) */
    void exitApplication();


    /** Downloads again the list of patients (and the data of the selected patient) */
    void refreshPatients();

    /** Downloads the questionnaires and the monitoring sessions of one patient */
    void selectPatient(Patient patient);

    /** Downloads one signal (ECG or EMG) of a session and shows it in a chart */
    void showSignal(MonitoringSession session, SignalMeasured signal);

    /** Saves the comment of the doctor about one session */
    void saveFeedback(MonitoringSession session, String feedback);
}
