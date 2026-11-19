package org.tourette.server.service;

import org.tourette.common.exceptions.*;
import org.tourette.common.model.enums.AccountStatus;
import org.tourette.common.model.enums.DoctorSpecialty;
import org.tourette.common.model.enums.Gender;
import org.tourette.server.service.security.InputValidator;
import org.tourette.server.service.security.PasswordHasher;

import java.time.LocalDate;

/**
 * Registration and login rules: validates the data, hashes the password and uses the DAO
 * <p>
 * Layers: ClientHandler (protocol) &rarr; AuthenticationService (rules) &rarr; UserDataAccessObject (SQL) &rarr; Database (SQLite file).
 * Each layer only talks to the next one, so each one can be understood and tested on its own.
 * <p>
 * The field checks are in {@link InputValidator}, shared with PatientService.
 */
public class AuthenticationService {
//
//    /** Same message for unknown user and wrong password, so nobody can discover which usernames exist */
//    private static final String LOGIN_FAILED = "Wrong username or password";
//
//    private final UserDataAccessObject userDao;
//
//    public AuthenticationService(UserDataAccessObject userDao) {
//        this.userDao = userDao;
//    }
//
//    /**
//     * Creates a patient account (users created dynamically)
//     *
//     * @param phone       optional: may be empty
//     * @param dateOfBirth optional: empty, or yyyy-MM-dd
//     * @return the id of the new user
//     * @throws InvalidInputException      if a field is not valid (the exception names the field)
//     * @throws UserAlreadyExistsException if the username is taken
//     * @throws StorageException           if the database fails
//     */
//    public int registerPatient(String username, String password, String name, String surname, String gender,
//                               String email, String phone, String dateOfBirth)
//            throws InvalidInputException, UserAlreadyExistsException, StorageException {
//        InputValidator.checkUsername(username);
//        InputValidator.checkPassword("password", password);
//        String cleanName = InputValidator.checkName("name", name);
//        String cleanSurname = InputValidator.checkName("surname", surname);
//        Gender parsedGender = InputValidator.parseEnum(Gender.class, gender, "gender");
//        String cleanEmail = InputValidator.checkEmail(email);
//        String cleanPhone = InputValidator.checkOptionalPhone(phone);
//        LocalDate birthDate = InputValidator.parseOptionalBirthDate(dateOfBirth);
//        if (userDao.exists(username)) {
//            throw new UserAlreadyExistsException(username);
//        }
//        String salt = PasswordHasher.newSalt();
//        return userDao.insertPatient(username, PasswordHasher.hash(password, salt), salt,
//                cleanName, cleanSurname, parsedGender, cleanEmail, cleanPhone, birthDate);
//    }
//
//    /**
//     * Creates a doctor account. It starts PENDING_APPROVAL: the doctor cannot log in
//     * until the administrator approves it
//     * @return the id of the new user
//     * @throws InvalidInputException      if a field is not valid
//     * @throws UserAlreadyExistsException if the username is taken
//     * @throws StorageException           if the database fails
//     */
//    public int registerDoctor(String username, String password, String name, String surname, String email,
//                              String specialty, String gender)
//            throws InvalidInputException, UserAlreadyExistsException, StorageException {
//        InputValidator.checkUsername(username);
//        InputValidator.checkPassword("password", password);
//        String cleanName = InputValidator.checkName("name", name);
//        String cleanSurname = InputValidator.checkName("surname", surname);
//        String cleanEmail = InputValidator.checkEmail(email);
//        DoctorSpecialty parsedSpecialty = InputValidator.parseEnum(DoctorSpecialty.class, specialty, "specialty");
//        Gender parsedGender = InputValidator.parseEnum(Gender.class, gender, "gender");
//        if (userDao.exists(username)) {
//            throw new UserAlreadyExistsException(username);
//        }
//        String salt = PasswordHasher.newSalt();
//        return userDao.insertDoctor(username, PasswordHasher.hash(password, salt), salt,
//                cleanName, cleanSurname, cleanEmail, parsedSpecialty, parsedGender);
//    }
//
//    /**
//     * Checks a username and password.
//     * @return the account of the user (without password data)
//     * @throws AccountPendingException if the password is right but the doctor is not approved yet
//     * @throws AuthenticationException if the user does not exist or the password is wrong
//     * @throws StorageException        if the database fails
//     */
//    public User login(String username, String password) throws AuthenticationException, StorageException {
//        UserDataAccessObject.StoredUser user = findWithPassword(username, password);
//        // Checked AFTER the password, so this message never reveals anything to someone without it
//        if (user.account().status() != AccountStatus.APPROVED) {
//            throw new AccountPendingException("Your doctor account is waiting for approval by the administrator");
//        }
//        return user.account();
//    }
//
//    /**
//     * Changes a password. The current password is required, so nobody can change someone
//     * else's password just by knowing the username (it also works for doctors still pending approval).
//     * @throws AuthenticationException if the user does not exist or the current password is wrong
//     * @throws InvalidInputException   if the new password is too short
//     * @throws StorageException        if the database fails
//     */
//    public void changePassword(String username, String currentPassword, String newPassword)
//            throws AuthenticationException, InvalidInputException, StorageException {
//        UserDataAccessObject.StoredUser user = findWithPassword(username, currentPassword);
//        InputValidator.checkPassword("newPassword", newPassword);
//        String salt = PasswordHasher.newSalt(); // a new salt every time the password changes
//        userDao.updatePassword(user.account().id(), PasswordHasher.hash(newPassword, salt), salt);
//    }
//
//    /** Finds the user and checks the password; both failures give the same message. */
//    private UserDataAccessObject.StoredUser findWithPassword(String username, String password)
//            throws AuthenticationException, StorageException {
//        if (username == null || password == null) {
//            throw new AuthenticationException(LOGIN_FAILED);
//        }
//        UserDataAccessObject.StoredUser user = userDao.findByUsername(username)
//                .orElseThrow(() -> new AuthenticationException(LOGIN_FAILED));
//        if (!PasswordHasher.matches(password, user.salt(), user.passwordHash())) {
//            throw new AuthenticationException(LOGIN_FAILED);
//        }
//        return user;
//    }
}


