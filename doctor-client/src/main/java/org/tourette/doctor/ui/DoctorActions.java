package org.tourette.doctor.ui;

import org.tourette.common.ui.CommonActions;

/**
 * Interface that lists every action / operation the doctor's GUI can trigger
 */
public interface DoctorActions extends CommonActions {
    //This method is called whenever the doctor clicks register
    void registerDoctor(String name, String surname, String email, String specialty, String gender);
    // todo should I include the Role?
    // todo include username and password???
}
