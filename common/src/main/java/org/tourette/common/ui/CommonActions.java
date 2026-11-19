package org.tourette.common.ui;

import org.tourette.common.model.enums.Role;

public interface CommonActions {
    // This method is called whenever the doctor clicks login
    void login(String username, String password);

    // Methods to handle navigation between screens
    void showLoginScreen();
    void showRegistrationAccountScreen();
    void showPasswordUpdateScreen(String username, String password);
    void handleRegistrationStep1(String username, String password, Role role);
    // Common callbacks for step 2 registration
    void registerDoctor(String name, String surname, String email, String specialty, String gender);
    void registerPatient(String name, String surname, String gender, String email, String telephone, String dob);
}
