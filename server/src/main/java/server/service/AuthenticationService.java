package server.service;

import server.exceptions.StorageException;
import server.model.Doctor;
import server.model.Patient;
import server.model.User;
import server.model.enums.AccountStatus;
import server.model.enums.DoctorSpecialty;
import server.model.enums.Gender;
import server.model.enums.Role;
import server.serverJDBC.DoctorManagerJDBC;
import server.serverJDBC.PatientManagerJDBC;
import server.serverJDBC.UserManagerJDBC;
import server.service.security.PasswordHasher;

import java.util.List;

/**
 * Class responsible for handling authentication, account/profile registration, doctor assignment, and patient profile updates
 * on the server.
 */
public class AuthenticationService {

    private final UserManagerJDBC userManager;
    private final DoctorManagerJDBC doctorManager;
    private final PatientManagerJDBC patientManager;

    /**
     * Constructor for the AuthService class that initialises the managers for those tables involved in user authentication
     * operations such as login or registration.
     * @param userManager UserManagerJDBC object.
     * @param doctorManager DoctorManagerJDBC object.
     * @param patientManager PatientManagerJDBC object.
     */
    public AuthenticationService(UserManagerJDBC userManager, DoctorManagerJDBC doctorManager, PatientManagerJDBC patientManager){
        // TODO SHOULD WE CHECK THE RECEIVED OBJECTS ARE NOT NULL?
        this.userManager = userManager;
        this.doctorManager = doctorManager;
        this.patientManager = patientManager;
    }

    /**
     * Method that implements the ManagerJDBC methods to insert a User received as parameter in the database.
     * The password is never stored: we create a new random salt and save only the PBKDF2 hash of password + salt.
     * @param user User object with the username, the typed password and the role.
     * @return the generated user ID.
     */
    public int RegisterUser(User user){
        // First, we check that all the fields are initialized using the validateNotBlank private method
        validateNotBlank(user.getUsername(), "Username is required");
        validateNotBlank(user.getPassword(), "Password is required");
        validateNotBlank(user.getRole().toString(), "Role is required");

        try {
            if (user.getUserID() != null) {
                throw new IllegalArgumentException("User already exists");
            } else if (userManager.getUserByUsername(user.getUsername()) != null) {
                throw new IllegalArgumentException("Username already used");
            } else{
                // The password becomes salt + hash here, so it never reaches the database as text
                String salt = PasswordHasher.newSalt();
                String passwordHash = PasswordHasher.hash(user.getPassword(), salt);
                user.setPassword(null); // we do not keep the typed password in memory after hashing it

                boolean successfulRegistration = userManager.register(user, passwordHash, salt);
                if(successfulRegistration){
                    return user.getUserID(); // which is actualized in the UserManagerJDBC method
                }
                throw new IllegalArgumentException("Error inserting the user in the database");
            }
        } catch(StorageException e){
            throw new IllegalStateException("Error finding user ", e);
        }
    }

    /**
     * Method that implements the PatientManagerJDBC and inserts the Patient received as parameter in the database.
     * @param patient Patient object to be inserted in the database.
     */
    public void registerPatient(Patient patient){
        // First, we check that all the fields are initialized using the validateNotBlank private method
        validateNotBlank(patient.getName(), "Name is required");
        validateNotBlank(patient.getSurname(), "Surname is required");
        validateNotBlank(patient.getEmail(), "Email is required");
        validateNotBlank(patient.getPhoneNumber(), "Phone number is requires");
        validateNotBlank(patient.getDateOfBirth().toString(), "Date of birth is required");
        validateNotBlank(patient.getGender().toString(), "Gender is required");

        try {
            patientManager.insertPatient(patient);
        } catch(StorageException e){
            throw new IllegalStateException("Error finding user ", e);
        }
    }

    /**
     * Method that deletes an account whose registration was never finished: USER_REGISTRATION (step 1) created it,
     * but CLIENT_REGISTRATION (step 2) never arrived, for example because the patient closed the application in the
     * middle. Without this, the username would stay blocked ("Username already used") and the login would always say
     * that the registration is not complete. Accounts that already have patient data are never deleted.
     * @param userID ID of the account created in step 1.
     * @return true if the account was deleted.
     */
    public boolean cancelUnfinishedRegistration(int userID){
        try {
            if (patientManager.getPatientByUserId(userID) != null) {
                return false; // the registration was finished: nothing to delete
            }
            return userManager.deleteUser(userID);
        } catch(StorageException e){
            throw new IllegalStateException("Error cancelling the unfinished registration ", e);
        }
    }

    /**
     * Method that logs in  patient. It receives a username and a password by parameter and calls the respective methods of
     * UserManager and PatientManager to retrieve the Patient object associated to the given credentials.
     * @param username String that contains the username of the patient
     * @param password String that contains the password of the patient.
     * @return the Patient object.
     */
    public Patient loginPatient(String username, String password){
        // First, we check that all the fields are initialized using the validateNotBlank private method
        validateNotBlank(username, "Username is required");
        validateNotBlank(password, "Password is required");

        try{
            // First, we retrieve the patient through the UserManager in order to get, by means of the
            // patient ID (which is the user ID) the patient object
            User user = userManager.getUserByUsernameAndPassword(username, password);

            // null means unknown username OR wrong password: we give the same message for both, so nobody can
            // find out which usernames exist
            if (user == null) {
                throw new IllegalArgumentException("Wrong username or password");
            }
            // A doctor or the administrator cannot enter through the patient application
            if (user.getRole() != Role.PATIENT) {
                throw new IllegalArgumentException("This account is not a patient account");
            }
            return patientManager.getPatientByUserId(user.getUserID());
        } catch(StorageException e){
            throw new IllegalStateException("Error finding user ", e);
        }
    }

    /**
     * Method tht retrieves the list of approved doctors.
     * @return a list of Doctor objects.
     */
    public List<Doctor> getAvailableDoctors(){
        try {
            return doctorManager.getListOfDoctorsByStatus(AccountStatus.APPROVED);
        } catch(StorageException e){
            throw new IllegalStateException("Error finding doctors ", e);
        }
    }

    /**
     * Doctor that receives two IDS (one of a patient and another one of a doctor and sets the received doctor ID as
     * the ID of the assigned doctor field of Patient of patientID received within the patients tble.
     * @param patientID int variable that contains the ID of the patient.
     * @param doctorID int variable that contains the ID of the doctor.
     */
    public void assignDoctorToPatient(int patientID, int doctorID){
        // First, we check that both received IDs are valid
        if(patientID <= 0 ){
            throw new IllegalArgumentException("Invalid patient ID");
        } else if(doctorID <= 0){
            throw new IllegalArgumentException("Invalid doctor ID");
        }
        try {
            boolean doctorAssignedSuccessfully = patientManager.updateAssignedDoctor(patientID, doctorID);
            // TODO I SHOULD ALSO ADD THE PATIENT TO THE LIST OF PATIENTS OF THE DOCTOR HERE

            if(!doctorAssignedSuccessfully){
                throw new IllegalStateException("Error assigning the doctor ");
            }

        } catch(StorageException e){
            throw new IllegalStateException("Error assigning the doctor ", e);
        }
    }

    /**
     * Method that receives a Patient instance and calls the appropriate method of PatientManagerJDBC to update the patient's data.
     * If the operation is unsuccessful, then we throw an exception.
     * @param patient Patient object that contains the information we wan to update in the database.
     */
    public void updatePatientsData(Patient patient){
        // First, we check that all the fields are initialized using the validateNotBlank private method
        validateNotBlank(patient.getName(), "Name is required");
        validateNotBlank(patient.getSurname(), "Surname is required");
        validateNotBlank(patient.getEmail(), "Email is required");
        validateNotBlank(patient.getPhoneNumber(), "Phone number is requires");
        validateNotBlank(patient.getDateOfBirth().toString(), "Date of birth is required");
        validateNotBlank(patient.getGender().toString(), "Gender is required");

        try{
            boolean successfulUpdate = patientManager.updatePatientsData(patient);

            if(!successfulUpdate){
                throw new IllegalStateException("Error updating the patient's information");
            }
        } catch(StorageException e){
            throw new IllegalStateException("Error assigning the doctor ", e);
        }
    }

    /**
     * Method that returns the data of one patient (used by UPDATE_PATIENT_INFO to keep the fields that do not change).
     * @param patientID ID of the patient (the same as its user ID).
     * @return the patient, or null if it does not exist.
     */
    public Patient getPatientById(int patientID){
        if(patientID <= 0){
            throw new IllegalArgumentException("Invalid patient ID");
        }
        try {
            return patientManager.getPatientByUserId(patientID);
        } catch(StorageException e){
            throw new IllegalStateException("Error finding the patient ", e);
        }
    }

    /**
     * Method that returns the data of one doctor (used by CHOOSE_DOCTOR to check that the doctor is approved).
     * @param doctorID ID of the doctor (the same as its user ID).
     * @return the doctor, or null if it does not exist.
     */
    public Doctor getDoctorById(int doctorID){
        if(doctorID <= 0){
            throw new IllegalArgumentException("Invalid doctor ID");
        }
        try {
            return doctorManager.getDoctorByUserId(doctorID);
        } catch(StorageException e){
            throw new IllegalStateException("Error finding the doctor ", e);
        }
    }
    // TODO ADD PASSWORD HASHERS HELPERS HERE

    // Doctor application

    /**
     * Method that registers a new doctor from the doctor application (DOCTOR_REGISTRATION). It creates the account
     * (username + hashed password, role DOCTOR) and the doctor profile in one step. The profile is PENDING_APPROVAL:
     * the doctor cannot log in until the administrator approves it in the server window, so nobody can become a
     * doctor of the hospital only by registering.
     * If the profile cannot be saved, the account is deleted again, so the username is not blocked.
     * @param user User object with role DOCTOR, the username and the typed password.
     * @param name name of the doctor.
     * @param surname surname of the doctor.
     * @param email email of the doctor.
     * @param doctorSpecialty specialty of the doctor.
     * @param gender gender of the doctor.
     * @return the generated doctor ID (the same as its user ID).
     */
    public int registerDoctor(User user, String name, String surname, String email, DoctorSpecialty doctorSpecialty, Gender gender){
        if(user == null || user.getRole() != Role.DOCTOR){
            throw new IllegalArgumentException("Only DOCTOR accounts can be registered as doctors");
        }
        validateNotBlank(name, "Name is required");
        validateNotBlank(surname, "Surname is required");
        validateNotBlank(email, "Email is required");
        if(doctorSpecialty == null || gender == null){
            throw new IllegalArgumentException("Specialty and gender are required");
        }

        int doctorID = RegisterUser(user); // step 1: the account (checks the username and hashes the password)
        try {
            // step 2: the doctor profile, waiting for the administrator
            doctorManager.insertDoctor(new Doctor(doctorID, name, surname, email, doctorSpecialty, gender,
                    AccountStatus.PENDING_APPROVAL));
            return doctorID;
        } catch(StorageException e){
            // Undo step 1, so the doctor can try again with the same username
            try {
                userManager.deleteUser(doctorID);
            } catch(StorageException deleteError){
                e.addSuppressed(deleteError);
            }
            throw new IllegalStateException("The doctor could not be registered. Please try again later", e);
        }
    }

    /**
     * Method that logs in a doctor (DOCTOR_LOGIN). Only accounts with role DOCTOR whose profile was approved by the
     * administrator can enter.
     * @param username username of the doctor.
     * @param password typed password (it is compared with the PBKDF2 hash, never stored).
     * @return the Doctor object.
     */
    public Doctor loginDoctor(String username, String password){
        validateNotBlank(username, "Username is required");
        validateNotBlank(password, "Password is required");

        try{
            User user = userManager.getUserByUsernameAndPassword(username, password);
            //the same message for an unknown username and a wrong password (nobody can find out which usernames exist)
            if (user == null) {
                throw new IllegalArgumentException("Wrong username or password");
            }
            //a patient or the administrator cannot enter through the doctor application
            if (user.getRole() != Role.DOCTOR) {
                throw new IllegalArgumentException("This account is not a doctor account");
            }
            Doctor doctor = doctorManager.getDoctorByUserId(user.getUserID());
            if (doctor == null) {
                throw new IllegalStateException("The registration of this account is not complete");
            }
            if (doctor.getStatus() != AccountStatus.APPROVED) {
                throw new IllegalStateException("Your account is waiting for the approval of the administrator");
            }
            return doctor;
        } catch(StorageException e){
            throw new IllegalStateException("Error finding user ", e);
        }
    }

    /**
     * Method that returns the patients that chose this doctor (GET_ASSIGNED_PATIENTS).
     * @param doctorID ID of the logged-in doctor.
     * @return the patients of the doctor, each one with its monitoring sessions.
     */
    public List<Patient> getPatientsOfDoctor(int doctorID){
        if(doctorID <= 0){
            throw new IllegalArgumentException("Invalid doctor ID");
        }
        try {
            return patientManager.getPatientsByDoctorId(doctorID);
        } catch(StorageException e){
            throw new IllegalStateException("Error finding the patients of the doctor ", e);
        }
    }

    /**
     * Private method used for checking that parameters are not null, so we can proceed with the desired operation.
     * @param field field to check.
     * @param exceptionMessage message to be thrown in the exception if the field happens to be null.
     */
    private void validateNotBlank(String field, String exceptionMessage){
        if(field == null || field.isBlank()){
            throw new IllegalArgumentException(exceptionMessage);
        }
    }
}