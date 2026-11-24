package patient.ui;

import org.tourette.common.model.SignsAndSymptoms;
import org.tourette.common.model.enums.SignalMeasured;
import org.tourette.common.ui.CommonActions;
import org.tourette.common.model.MonitoringSession;

import java.util.List;

public interface PatientActions extends CommonActions {
    //This method is called whenever the doctor clicks register
    void registerPatient(String name, String surname, String gender, String email, String telephone, String dob);
    // TODO should I include the Role??
    // TODO include the username and password??

    // Method used for showing the patient's principal panel
    void showMainPanelPatient();

    // Method used to update a patient's personal data
    void updatePatientData(String updatedName, String updatedSurname, String updatedEmail, String updatedPhone, String updatedDob);

    // Method used for showing the patient the settings panel (where they can change their personal data)
    void showAccountSettingsScreen();

    // These 2 functions are used to show the user the "My doctor" or "Find a doctor" panel.
    void showDoctorSearchDialog();
    void assignDoctorToPatient(int doctorID);

    void showAssignedDoctorDetailsDialog();

    void disconnect(); // this method could be in the common package

    void registerSignsAndSymptoms();
    void submitSignsAndSymptoms(SignsAndSymptoms signsAndSymptomsQuestionnaire);

    void showMedicalReports(); // should this method receive a patientID as parameter?
    void exportSessionsAsPDF(List<MonitoringSession> sessionsToBeExportedAsPDF, List<SignsAndSymptoms> questionnaires); // Method that exports provided sessions to PDF

    void showNotificationCenter();

    void showChooseSignalToMonitorScreen(SignsAndSymptoms questionnaire);
    void showStartCancelMonitoringPanel(SignalMeasured signalMeasured, SignsAndSymptoms questionnaire);

}
