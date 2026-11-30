package patient.ui;

import patient.exceptions.InvalidInputException;
import patient.model.Doctor;
import patient.model.SignsAndSymptoms;
import patient.model.User;
import patient.model.enums.SignalMeasured;
import patient.model.MonitoringSession;

import java.util.List;

/**
 * Defines the action that the patient's GUI can perform.
 */
public interface PatientActions {

    /// BUSINESS LOGIC METHODS
    // LOGIN AND REGISTRATION
    void login(String username, String password) throws InvalidInputException; // this method is called whenever the patient clicks login

    void registerUser(User user);

    void registerPatient(String name, String surname, String gender, String email, String telephone, String dob) throws InvalidInputException; // this
    // method is called whenever the doctor clicks register

    void updatePatientData(String updatedName, String updatedSurname, String updatedEmail, String updatedPhone, String updatedDob); // method used to
    // update a patient's personal data

    void retrieveAvailableDoctorSearch(); // this method is used to show the user the "My doctor" or "Find a doctor" panel

    void assignDoctorToPatient(int doctorID);

    void retrieveAssignedDoctorDetails();

    void disconnect(); // this method could be in the common package

    void registerSignsAndSymptoms(SignsAndSymptoms signsAndSymptomsQuestionnaire);

    void startMonitoring(); // starts the physiological signal acquisition

    void cancelMonitoring(); // cancels the current monitoring workflow

    void submitMonitoringWorkflow(); // sends questionnaire -> monitoring session -> 60 blocks of frames to the hospital

    void retrieveMedicalReports(); // should this method receive a patientID as parameter?

    void exportSessionsAsPDF(List<MonitoringSession> sessionsToBeExportedAsPDF, List<SignsAndSymptoms> questionnaires); // Method that exports provided sessions to PDF



    /// METHODS USED TO SHOW A PANEL

    void showLoginPanel();

    void showPasswordUpdatePanel(String username, String password);

    void showRegistrationAccountPanel();

    void showRegisterPersonalInfoPatientPanel();

    // Method used for showing the patient's principal panel
    void showPatientMainPanel();

    // Method used for showing the patient the settings panel (where they can change their personal data)
    void showAccountSettingsPanel();

    void showDoctorSearchPanel(List<Doctor> availableDoctors);

    void showAssignedDoctorDetailsPanel(Doctor assignedDoc);

    void showRegisterSignsAndSymptomsPanel();

    void showMedicalReportsPanel(List<MonitoringSession> monitoringSessions);

    void showChooseSignalToMonitorPanel();

    void showStartCancelMonitoringPanel(SignalMeasured signalMeasured);

    void showMonitoringSubmissionPanel();
}
