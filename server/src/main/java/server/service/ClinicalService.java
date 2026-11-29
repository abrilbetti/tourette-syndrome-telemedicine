package server.service;

import server.exceptions.StorageException;
import server.model.MonitoringSession;
import server.model.SignsAndSymptoms;
import server.serverJDBC.MonitoringSessionManagerJDBC;
import server.serverJDBC.SignsAndSymptomsManagerJDBC;
import java.time.LocalDateTime;
import java.util.List;

/**
 * This class is responsible for managing the storing of signs and symptoms, creating and updating monitoring sessions
 * and retrieving them when a patient asks for it.
 */
public class ClinicalService {

    private final SignsAndSymptomsManagerJDBC signsAndSymptomsManager;
    private final MonitoringSessionManagerJDBC monitoringSessionManager;

    /**
     * Constructor for ClinicalService class,which receives two instances of JDBC managers: signs and symptoms and
     * monitoring session.
     * @param signsAndSymptomsManager Instance of SignsAndSymptomsManagerJDBC
     * @param monitoringSessionManager Instance of MonitoringSessionManagerJDBC
     */
    public ClinicalService(SignsAndSymptomsManagerJDBC signsAndSymptomsManager, MonitoringSessionManagerJDBC monitoringSessionManager){
        this.signsAndSymptomsManager = signsAndSymptomsManager;
        this.monitoringSessionManager = monitoringSessionManager;
    }

    /**
     * Method that receives a signs and symptoms questionnaire by parameter and calls the appropriate method of
     * SignsAndSymptomsManagerJDBC in order to insert the questionnaire in the database.
     * @param questionnaire SignsAndSymptoms instance.
     * @return the generated ID for the questionnaire once it is inserted in the database.
     */
    public int submitSignsAndSymptoms(SignsAndSymptoms questionnaire){
        // First, we check that all the fields are initialized using the validateNotBlank private method
    // TODO CHECK IF THE QUESTIONNAIRE FIELDS ARE NULL OR NOT??
//        validateNotBlank(questionnaire.getDailyLifeInterferenceLevel(), "Daily life interference level is required");
//        validateNotBlank(questionnaire.getFatigueLevel(), "Fatigue level is required");
//        validateNotBlank(questionnaire.getHasMotorTics().toString(), "Email is required");
//        validateNotBlank(patient.getPhoneNumber(), "Phone number is requires");
//        validateNotBlank(patient.getDateOfBirth().toString(), "Date of birth is required");
//        validateNotBlank(patient.getGender().toString(), "Gender is required");

        try {
            boolean successfulInsertion = signsAndSymptomsManager.insertSignsAndSymptoms(questionnaire);

            if(successfulInsertion){
                return questionnaire.getSignsAndSymptomsID();
            }
            throw new IllegalArgumentException("Error inserting the signs and symptoms questionnaire in the database");

        } catch(StorageException e){
            throw new IllegalStateException("Error inserting the signs and symptoms questionnaire ", e);
        }
    }

    /**
     * Method that receives a monitoring session object by parameter and calls the appropriate method of
     * MonitoringSessionManagerJDBC in order to insert the session in the database.
     * @param monitoringSession MonitoringSession instance.
     * @return the generated ID for the session once it is inserted in the database.
     */
    public int submitMonitoringSession(MonitoringSession monitoringSession){
        // First, we check that all the fields are initialized using the validateNotBlank private method
        // TODO CHECK IF THE MONITORING SESSION FIELDS ARE NULL OR NOT??
//        validateNotBlank(questionnaire.getDailyLifeInterferenceLevel(), "Daily life interference level is required");
//        validateNotBlank(questionnaire.getFatigueLevel(), "Fatigue level is required");
//        validateNotBlank(questionnaire.getHasMotorTics().toString(), "Email is required");
//        validateNotBlank(patient.getPhoneNumber(), "Phone number is requires");
//        validateNotBlank(patient.getDateOfBirth().toString(), "Date of birth is required");
//        validateNotBlank(patient.getGender().toString(), "Gender is required");

        try {
            boolean successfulInsertion = monitoringSessionManager.insertMonitoringSession(monitoringSession);

            if(successfulInsertion){
                return monitoringSession.getMonitoringSessionID();
            }
            throw new IllegalArgumentException("Error inserting the monitoring session in the database");

        } catch(StorageException e){
            throw new IllegalStateException("Error inserting the monitoring session ", e);
        }
    }

    /**
     * Method that receives a patient ID as parameter and calls the appropriate method from MonitoringSessionManagerJDBC
     * that retrieves a list of all the MonitoringSession instances associated to that patient.
     * @param patientID int variable that contains the ID of the patient whose sessions we want to retrieve.
     * @return a list of monitoring sessions associated to the patient.
     */
    public List<MonitoringSession> getMonitoringSessions(int patientID){
        // First, we check that both received IDs are valid
        if(patientID <= 0 ){
            throw new IllegalArgumentException("Invalid patient ID");
        }

        try{
            return monitoringSessionManager.getMonitoringSessionsByPatientId(patientID);
        } catch(StorageException e){
            throw new IllegalStateException("Error retrieving monitoring sessions ", e);
        }
    }

    /**
     * Method that returns all the signs and symptoms questionnaires of a patient (GET_SIGNS_AND_SYMPTOMS_QUESTIONNAIRES).
     * @param patientID ID of the patient.
     * @return list of questionnaires (empty if the patient has not sent any).
     */
    public List<SignsAndSymptoms> getSignsAndSymptomsQuestionnaires(int patientID){
        if(patientID <= 0){
            throw new IllegalArgumentException("Invalid patient ID");
        }
        try{
            return signsAndSymptomsManager.getSignsAndSymptomsByPatientId(patientID);
        } catch(StorageException e){
            throw new IllegalStateException("Error retrieving the signs and symptoms questionnaires ", e);
        }
    }

    /**
     * Method that returns one questionnaire. The server uses it to check that a new monitoring session is linked to
     * a questionnaire of the same patient.
     * @param signsAndSymptomsID ID of the questionnaire.
     * @return the questionnaire, or null if it does not exist.
     */
    public SignsAndSymptoms getSignsAndSymptomsById(int signsAndSymptomsID){
        if(signsAndSymptomsID <= 0){
            throw new IllegalArgumentException("Invalid signs and symptoms ID");
        }
        try{
            return signsAndSymptomsManager.getSignsAndSymptomsByID(signsAndSymptomsID);
        } catch(StorageException e){
            throw new IllegalStateException("Error retrieving the signs and symptoms questionnaire ", e);
        }
    }

    /**
     * Method that returns one monitoring session. The server uses it to check that a doctor only reads the signals
     * of his/her own patients and only comments on their sessions.
     * @param monitoringSessionID ID of the monitoring session.
     * @return the monitoring session, or null if it does not exist.
     */
    public MonitoringSession getMonitoringSessionById(int monitoringSessionID){
        if(monitoringSessionID <= 0){
            throw new IllegalArgumentException("Invalid monitoring session ID");
        }
        try{
            return monitoringSessionManager.getMonitoringSessionById(monitoringSessionID);
        } catch(StorageException e){
            throw new IllegalStateException("Error retrieving the monitoring session ", e);
        }
    }

    /**
     * Method that saves the comment of the doctor about a monitoring session (SUBMIT_FEEDBACK), together with the
     * date and time of the server. A new comment replaces the previous one.
     * @param monitoringSessionID ID of the monitoring session.
     * @param feedback text written by the doctor.
     */
    public void saveDoctorFeedback(int monitoringSessionID, String feedback){
        if(monitoringSessionID <= 0){
            throw new IllegalArgumentException("Invalid monitoring session ID");
        }
        validateNotBlank(feedback, "The feedback cannot be empty");
        try{
            monitoringSessionManager.saveDoctorFeedback(monitoringSessionID, feedback, LocalDateTime.now());
        } catch(StorageException e){
            throw new IllegalStateException("Error saving the feedback ", e);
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
