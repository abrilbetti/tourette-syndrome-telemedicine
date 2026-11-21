package org.tourette.common.ui;

import org.tourette.common.model.enums.Role;

public interface CommonActions extends LoginActions{
    void showRegistrationAccountScreen();

    void handleRegistrationStep1(String username, String password, Role role);

    // Common callbacks for step 2 registration
    void registerDoctor(String name, String surname, String email, String specialty, String gender);

    void registerPatient(String name, String surname, String gender, String email, String telephone, String dob);
}
