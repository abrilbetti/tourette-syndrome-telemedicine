package org.tourette.doctor.ui;

/**
 * Interface that lists every action / operation the doctor's GUI can trigger
 */
public interface DoctorActions {
    // This method is called whenever the doctor clicks login
    void login(String username, String password);

    // Methods to handle navigation between screens
    void showLoginScreen();
    void showRegistrationPersonalInfoScreen();
    void showRegistrationAccountScreen();

    //This method is called whenever the doctor clicks register
    void registerDoctor(String name, String surname, String specialty, String gender);
    // TODO add the username and password to the registerDoctor method once I've done step 2 of the registration

    void updatePassword(String username);
}
