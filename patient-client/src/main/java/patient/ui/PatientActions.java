package patient.ui;

import org.tourette.common.ui.CommonActions;

public interface PatientActions extends CommonActions {
    //This method is called whenever the doctor clicks register
    void registerPatient(String name, String surname, String gender, String email, String telephone, String dob);
    // TODO should I include the Role??
    // TODO include the username and password??

}
