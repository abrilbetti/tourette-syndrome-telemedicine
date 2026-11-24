package org.tourette.common.ui;

import org.tourette.common.exceptions.InvalidInputException;

public interface LoginActions {
    // This method is called whenever the doctor clicks login
    void login(String username, String password) throws InvalidInputException;

    // Methods to handle navigation between screens
    void showLoginScreen();

    void showPasswordUpdateScreen(String username, String password);

}
