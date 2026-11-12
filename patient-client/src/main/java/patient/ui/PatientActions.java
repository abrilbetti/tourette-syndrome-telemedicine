package patient.ui;

import org.tourette.common.ui.CommonActions;

public interface PatientActions extends CommonActions {
    //This method is called whenever the doctor clicks register
    void registerPatient(String name, String surname, String gender, String email, String telephone, String dob);
    // TODO should I include the Role??
    // TODO include the username and password??

    // Method used for changing the patient's personal data
    void changePersonalData();

    // Method used for showing the patient the settings panel (where they can change their personal data)
    void showAccountSettingsScreen();

    // These 2 functions are used to show the user the "My doctor" or "Find a doctor" panel.
    void showDoctorSearchDialog();
    void showAssignedDoctorDetailsDialog();

    void disconnect(); // this method could be in the common package

    void registerSymptomsAndSignals();

    void showMedicalReports(); // should this method receive a patientID as parameter?


}
