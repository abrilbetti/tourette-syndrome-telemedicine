package org.tourette.server.security;

import org.tourette.common.exceptions.*;
import org.tourette.common.model.AccountStatus;
import org.tourette.common.model.DoctorSpecialty;
import org.tourette.common.model.Gender;
import org.tourette.server.db.UserDataAccessObject;
import org.tourette.server.model.UserAccount;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.regex.Pattern;

/**
 * Registration and login rules: validates the data, hashes the password and uses the DAO
 * <p>
 * Layers: ClientHandler (protocol) &rarr; AuthenticationService (rules) &rarr; UserDao (SQL) &rarr; Database (SQLite file).
 * Each layer only talks to the next one, so each one can be understood and tested on its own.
 * <p>
 * The GUI already checks the fields, but the server checks them again: a server must never
 * trust what arrives through the network.
 */
public class AuthenticationService {

    private static final Pattern USERNAME = Pattern.compile("[A-Za-z0-9._-]{3,30}"); // For username: numbers, letters, dash, from 3 to 30 characters
    private static final Pattern EMAIL = Pattern.compile("[^@\\s]+@[^@\\s]+\\.[^@\\s]+"); //must have an @, text and dot
    private static final Pattern PHONE = Pattern.compile("\\+?[0-9 ]{6,20}"); //permits usage of  a + and numbers
    private static final int MIN_PASSWORD_LENGTH = 8;
    private static final int MAX_NAME_LENGTH = 50;
    private static final LocalDate OLDEST_BIRTH_DATE = LocalDate.of(1900, 1, 1);

    /** Same message for unknown user and wrong password, so nobody can discover which usernames exist */
    private static final String LOGIN_FAILED = "Wrong username or password";

    private final UserDataAccessObject userDao;

    public AuthenticationService(UserDataAccessObject userDao) {
        this.userDao = userDao;
    }

    /**
     * Creates a patient account (users created dynamically)
     *
     * @param phone       optional: may be empty
     * @param dateOfBirth optional: empty, or yyyy-MM-dd
     * @return the id of the new user
     * @throws InvalidInputException      if a field is not valid (the exception names the field)
     * @throws UserAlreadyExistsException if the username is taken
     * @throws StorageException           if the database fails
     */
    public int registerPatient(String username, String password, String name, String surname, String gender,
                               String email, String phone, String dateOfBirth)
            throws InvalidInputException, UserAlreadyExistsException, StorageException {
        checkAccount(username, password);
        checkName("name", name);
        checkName("surname", surname);
        Gender parsedGender = parseEnum(Gender.class, gender, "gender");
        checkEmail(email);
        String cleanPhone = isBlank(phone) ? null : phone.trim();
        if (cleanPhone != null && !PHONE.matcher(cleanPhone).matches()) {
            throw new InvalidInputException("phone", "must have 6-20 digits (spaces and a leading + allowed)");
        }
        LocalDate birthDate = parseBirthDate(dateOfBirth);
        if (userDao.exists(username)) {
            throw new UserAlreadyExistsException(username);
        }
        String salt = PasswordHasher.newSalt();
        return userDao.insertPatient(username, PasswordHasher.hash(password, salt), salt,
                name.trim(), surname.trim(), parsedGender, email.trim(), cleanPhone, birthDate);
    }

    /**
     * Creates a doctor account. It starts PENDING_APPROVAL: the doctor cannot log in
     * until the administrator approves it
     *
     * @return the id of the new user
     * @throws InvalidInputException      if a field is not valid
     * @throws UserAlreadyExistsException if the username is taken
     * @throws StorageException           if the database fails
     */
    public int registerDoctor(String username, String password, String name, String surname, String email,
                              String specialty, String gender)
            throws InvalidInputException, UserAlreadyExistsException, StorageException {
        checkAccount(username, password);
        checkName("name", name);
        checkName("surname", surname);
        checkEmail(email);
        DoctorSpecialty parsedSpecialty = parseEnum(DoctorSpecialty.class, specialty, "specialty");
        Gender parsedGender = parseEnum(Gender.class, gender, "gender");
        if (userDao.exists(username)) {
            throw new UserAlreadyExistsException(username);
        }
        String salt = PasswordHasher.newSalt();
        return userDao.insertDoctor(username, PasswordHasher.hash(password, salt), salt,
                name.trim(), surname.trim(), email.trim(), parsedSpecialty, parsedGender);
    }

    /**
     * Checks a username and password.
     *
     * @return the account of the user (without password data)
     * @throws AccountPendingException if the password is right but the doctor is not approved yet
     * @throws AuthenticationException if the user does not exist or the password is wrong
     * @throws StorageException        if the database fails
     */
    public UserAccount login(String username, String password) throws AuthenticationException, StorageException {
        if (username == null || password == null) {
            throw new AuthenticationException(LOGIN_FAILED);
        }
        UserDataAccessObject.StoredUser user = userDao.findByUsername(username)
                .orElseThrow(() -> new AuthenticationException(LOGIN_FAILED));
        if (!PasswordHasher.matches(password, user.salt(), user.passwordHash())) {
            throw new AuthenticationException(LOGIN_FAILED);
        }
        // Checked AFTER the password, so this message never reveals anything to someone without it
        if (user.account().status() != AccountStatus.APPROVED) {
            throw new AccountPendingException("Your doctor account is waiting for approval by the administrator");
        }
        return user.account();
    }

    // Validation methods

    private static void checkAccount(String username, String password) throws InvalidInputException {
        if (username == null || !USERNAME.matcher(username).matches()) {
            throw new InvalidInputException("username", "3-30 characters: letters, digits, '.', '_' or '-'");
        }
        if (password == null || password.length() < MIN_PASSWORD_LENGTH) {
            throw new InvalidInputException("password", "must have at least " + MIN_PASSWORD_LENGTH + " characters");
        }
    }

    private static void checkName(String field, String value) throws InvalidInputException {
        if (isBlank(value)) {
            throw new InvalidInputException(field, "is required");
        }
        if (value.trim().length() > MAX_NAME_LENGTH) {
            throw new InvalidInputException(field, "must have at most " + MAX_NAME_LENGTH + " characters");
        }
    }

    private static void checkEmail(String email) throws InvalidInputException {
        if (email == null || !EMAIL.matcher(email.trim()).matches()) {
            throw new InvalidInputException("email", "is not a valid e-mail address");
        }
    }

    private static LocalDate parseBirthDate(String text) throws InvalidInputException {
        if (isBlank(text)) {
            return null;
        }
        try {
            LocalDate date = LocalDate.parse(text.trim()); // format yyyy-MM-dd
            if (date.isAfter(LocalDate.now()) || date.isBefore(OLDEST_BIRTH_DATE)) {
                throw new InvalidInputException("dateOfBirth", "must be between 1900-01-01 and today");
            }
            return date;
        } catch (DateTimeParseException e) {
            throw new InvalidInputException("dateOfBirth", "must use the format yyyy-MM-dd, e.g. 2004-03-15");
        }
    }

    /**
     * Converts text such as "FEMALE" into the matching enum constant.
     * Generic method, it works for Gender, DoctorSpecialty or any other enum.
     * No need to do duplicates codes for Enum
     */
    private static <E extends Enum<E>> E parseEnum(Class<E> type, String text, String field)
            throws InvalidInputException {
        if (!isBlank(text)) {
            for (E constant : type.getEnumConstants()) {
                if (constant.name().equalsIgnoreCase(text.trim())) {
                    return constant;
                }
            }
        }
        throw new InvalidInputException(field, "is not a valid value");
    }

    private static boolean isBlank(String text) {
        return text == null || text.isBlank();
    }
}


