package org.tourette.doctor.ui;

/**
 * Interface that lists every action / operation the doctor's GUI can trigger
 */
public interface DoctorActions {

    void showLoginScreen();

    void showPasswordUpdateScreen(String username, String password);

    void showRegistrationAccountScreen();

    void registerUser(User user);


    //This method is called whenever the doctor clicks register
    void registerDoctor(String name, String surname, String email, String specialty, String gender);
    // todo should I include the Role?
    // todo include username and password???
}
