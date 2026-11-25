package org.tourette.common.ui;

import org.tourette.common.exceptions.InvalidInputException;
import org.tourette.common.model.Doctor;
import org.tourette.common.model.Patient;
import org.tourette.common.model.User;
import org.tourette.common.model.enums.Role;

public interface CommonActions extends LoginActions{
    void showRegistrationAccountScreen();

    void registerUser(User user);

    // Common callbacks for step 2 registration
    void registerDoctor(String name, String surname, String email, String specialty, String gender);

    void registerPatient(String name, String surname, String gender, String email, String phone, String dob) throws InvalidInputException;
}
