package org.tourette.common.ui;

import org.tourette.common.model.Role;

public interface CommonActions {
    // This method is called whenever the doctor clicks login
    void login(String username, String password);

    // Methods to handle navigation between screens
    void showLoginScreen();
    void showRegistrationAccountScreen();
    void showPasswordUpdateScreen(String username, String password);
    void handleRegistrationStep1(String username, String password, Role role);
}
