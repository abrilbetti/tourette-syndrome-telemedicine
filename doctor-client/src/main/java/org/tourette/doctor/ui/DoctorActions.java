package org.tourette.doctor.ui;

import org.tourette.common.ui.CommonActions;

/**
 * Interface that lists every action / operation the doctor's GUI can trigger
 */
public interface DoctorActions extends CommonActions {
    //This method is called whenever the doctor clicks register
    void registerDoctor(String name, String surname, String specialty, String gender);
    // TODO add the username and password to the registerDoctor method once I've done step 2 of the registration
   // void showRegistrationPersonalInfoScreen();
}
