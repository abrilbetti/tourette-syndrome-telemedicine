package patient.infrastructure.protocol;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.junit.jupiter.api.function.Executable;
import patient.model.Doctor;
import patient.model.MonitoringSession;
import patient.model.Patient;
import patient.model.SignsAndSymptoms;
import patient.model.enums.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class PatientProtocolTest {
    private PatientProtocol patientProtocol;

    @BeforeEach
    void setUp() {
        patientProtocol = new PatientProtocol();
    }

    /*
    * NOTE: I have found out that we should not catch any exception within JUnit tests.
    * If we wrap our tests code in a try-catch block and only print the error , JUnit thinks the test succeeded
    * because the method finished without crashing! => FALSE POSITIVES
    * When a JUnit test method throws an unhandled exception, the JUnit test runner itself catches it and automatically
    * marks the test as FAILED
    */

    /// TESTS FOR CHECKING SUCCESSFUL RESPONSES (correct interpretation of OK responses)
    @Test
    void testValidSuccessfulFromUserRegistrationResponse() throws PatientProtocolException { // We propagate the exception because we do not
        //expect an exception to occur. If one is thrown, JUnit will automatically mark the test as failed
        String json = """
            {
                "type": "RESPONSE",
                "action": "USER_REGISTRATION",
                "status": "OK",
                "data": {
                    "userID": 15
                }
            }
            """;

        int userID = patientProtocol.fromJsonUserRegistration(json);
        assertEquals(15, userID);
    }

    @Test
    void testValidSuccessfulFromClientRegistrationResponse() throws PatientProtocolException {
        String json = """
            {
                "type": "RESPONSE",
                "action": "CLIENT_REGISTRATION",
                "status": "OK"
            }
            """;
        boolean successfulRegistration = patientProtocol.fromJsonClientRegistration(json);
        assertTrue(successfulRegistration);
    }

    @Test
    void testValidSuccessfulFromLoginResponse() throws PatientProtocolException {
        String json = """
            {
                "type": "RESPONSE",
                "action": "LOGIN",
                "status": "OK",
                "data": {
                    "patientID": 15,
                    "assignedDoctorID": 7,
                    "name": "Ana",
                    "surname": "Garcia",
                    "email": "ana@example.com",
                    "phoneNumber": "612345678",
                    "dateOfBirth": "2000-05-15",
                    "gender": "FEMALE",
                    "monitoringSessionList": []
                }
            }
            """;
        Patient patient = patientProtocol.fromJsonLogin(json);
        assertNotNull(patient);

        assertEquals(15, patient.getPatientID());
        assertEquals(7, patient.getAssignedDoctorID());
        assertEquals("Ana", patient.getName());
        assertEquals("Garcia", patient.getSurname());
        assertEquals("ana@example.com", patient.getEmail());
        assertEquals("612345678", patient.getPhoneNumber());
        assertEquals(LocalDate.of(2000, 5, 15), patient.getDateOfBirth());
        assertEquals(Gender.FEMALE, patient.getGender());

        assertNotNull(patient.getMonitoringSessionList());
        assertTrue(patient.getMonitoringSessionList().isEmpty());
    }

    @Test
    void testValidSuccessfulFromSignsAndSymptomsResponse() throws PatientProtocolException {
        String json = """
            {
                "type": "RESPONSE",
                "action": "SUBMIT_SIGNS_AND_SYMPTOMS",
                "status": "OK",
                "data": {
                    "signsAndSymptomsID": 25
                }
            }
            """;
        int signsAndSymptomsID = patientProtocol.fromJsonSignsAndSymptoms(json);
        assertEquals(25, signsAndSymptomsID);
    }

    @Test
    void testValidSuccessfulFromMonitoringResponse() throws PatientProtocolException {
        String json = """
            {
                "type": "RESPONSE",
                "action": "SUBMIT_MONITORING",
                "status": "OK"
            }
            """;
        int response = patientProtocol.fromJsonMonitoring(json);
        assertEquals(PatientProtocol.SUCCESSFUL_SUBMISSION, response);
    }

    @Test
    void testValidSuccessfulFromMonitoringSessionResponse() throws PatientProtocolException {
        String json = """
            {
                "type": "RESPONSE",
                "action": "SUBMIT_MONITORING_SESSION",
                "status": "OK",
                "data": {
                    "monitoringSessionID": 30
                }
            }
            """;
        int monitoringSessionID = patientProtocol.fromJsonMonitoringSession(json);
        assertEquals(30, monitoringSessionID);
    }

    @Test
    void testValidSuccessfulFromGetMonitoringSessionsResponse() throws PatientProtocolException {
        String json = """
            {
                "type": "RESPONSE",
                "action": "GET_MONITORING_SESSIONS",
                "status": "OK",
                "data": [
                    {
                        "monitoringSessionID": 30,
                        "patientID": 15,
                        "signsAndSymptomsID": 25,
                        "startTime": "2026-11-27T10:00:00",
                        "endTime": "2026-11-27T10:10:00",
                        "monitoringState": "COMPLETED_MONITORING",
                        "signalMeasured": "BOTH"
                    },
                    {
                        "monitoringSessionID": 31,
                        "patientID": 15,
                        "signsAndSymptomsID": 26,
                        "startTime": "2026-11-28T11:00:00",
                        "endTime": "2026-11-28T11:10:00",
                        "monitoringState": "COMPLETED_MONITORING",
                        "signalMeasured": "EMG"
                    }
                ]
            }
            """;
        List<MonitoringSession> monitoringSessions = patientProtocol.fromJsonGetMonitoringSessions(json);
        assertNotNull(monitoringSessions);
        assertEquals(2, monitoringSessions.size());

        // Validate the first monitoring session
        MonitoringSession firstSession = monitoringSessions.get(0);

        assertEquals(30, firstSession.getMonitoringSessionID());
        assertEquals(15, firstSession.getPatientID());
        assertEquals(25, firstSession.getSignsAndSymptomsID());
        assertEquals(LocalDateTime.of(2026, 11, 27, 10, 0), firstSession.getStartTime());
        assertEquals(LocalDateTime.of(2026, 11, 27, 10, 10), firstSession.getEndTime());
        assertEquals(MonitoringState.COMPLETED_MONITORING, firstSession.getMonitoringState());
        assertEquals(SignalMeasured.BOTH, firstSession.getSignalMeasured());

        // Validate the second monitoring session
        MonitoringSession secondSession = monitoringSessions.get(1);
        assertEquals(31, secondSession.getMonitoringSessionID());
        assertEquals(15, secondSession.getPatientID());
        assertEquals(26, secondSession.getSignsAndSymptomsID());
        assertEquals(LocalDateTime.of(2026, 11, 28, 11, 0), secondSession.getStartTime());
        assertEquals(LocalDateTime.of(2026, 11, 28, 11, 10), secondSession.getEndTime());
        assertEquals(MonitoringState.COMPLETED_MONITORING, secondSession.getMonitoringState());
        assertEquals(SignalMeasured.EMG, secondSession.getSignalMeasured());
    }

    @Test
    void testValidSuccessfulFromGetDoctorsResponse() throws PatientProtocolException {
        String json = """
            {
                "type": "RESPONSE",
                "action": "GET_DOCTORS",
                "status": "OK",
                "data": [
                    {
                        "doctorID": 7,
                        "name": "Maria",
                        "surname": "Lopez",
                        "email": "maria@example.com",
                        "doctorSpecialty": "NEUROLOGY",
                        "gender": "FEMALE",
                        "status": "APPROVED"
                    },
                    {
                        "doctorID": 8,
                        "name": "Carlos",
                        "surname": "Martin",
                        "email": "carlos@example.com",
                        "doctorSpecialty": "PSYCHIATRY",
                        "gender": "MALE",
                        "status": "APPROVED"
                    }
                ]
            }
            """; // NOTE: notice that for this request, we expect a JSON array within the "data" filed according to our established protocol
        List<Doctor> doctors = patientProtocol.fromJsonGetDoctors(json);
        assertNotNull(doctors);
        assertEquals(2, doctors.size());

        // Validate the first doctor
        Doctor firstDoctor = doctors.get(0);
        assertEquals(7, firstDoctor.getDoctorID());
        assertEquals("Maria", firstDoctor.getName());
        assertEquals("Lopez", firstDoctor.getSurname());
        assertEquals("maria@example.com", firstDoctor.getEmail());
        assertEquals(DoctorSpecialty.NEUROLOGY, firstDoctor.getDoctorSpecialty());
        assertEquals(Gender.FEMALE, firstDoctor.getGender());
        assertEquals(AccountStatus.APPROVED, firstDoctor.getStatus());

        // Validate the second doctor
        Doctor secondDoctor = doctors.get(1);
        assertEquals(8, secondDoctor.getDoctorID());
        assertEquals("Carlos", secondDoctor.getName());
        assertEquals("Martin", secondDoctor.getSurname());
        assertEquals("carlos@example.com", secondDoctor.getEmail());
        assertEquals(DoctorSpecialty.PSYCHIATRY, secondDoctor.getDoctorSpecialty());
        assertEquals(Gender.MALE, secondDoctor.getGender());
        assertEquals(AccountStatus.APPROVED, secondDoctor.getStatus());
    }

    @Test
    void testValidSuccessfulFromChooseDoctorResponse() throws PatientProtocolException {
        String json = """
            {
                "type": "RESPONSE",
                "action": "CHOOSE_DOCTOR",
                "status": "OK"
            }
            """;
        boolean successfulAssignment = patientProtocol.fromJsonChooseDoctor(json);
        assertTrue(successfulAssignment);
    }

    @Test
    void testValidSuccessfulFromUpdatePatientInfoResponse() throws PatientProtocolException {
        String json = """
            {
                "type": "RESPONSE",
                "action": "UPDATE_PATIENT_INFO",
                "status": "OK"
            }
            """;
        boolean successfulUpdate = patientProtocol.fromJsonUpdatePatientInfo(json);
        assertTrue(successfulUpdate);
    }

    @Test
    void testValidSuccessfulFromGetSignsAndSymptomsQuestionnairesResponse() throws PatientProtocolException {
        String json = """
            {
                "type": "RESPONSE",
                "action": "GET_SIGNS_AND_SYMPTOMS_QUESTIONNAIRES",
                "status": "OK",
                "data": [
                    {
                        "signsAndSymptomsID": 25,
                        "patientID": 15,
                        "hasMotorTics": true,
                        "hasVocalTics": false,
                        "ticSeverityLevel": 3,
                        "hasMuscleTension": true,
                        "hasPremonitoryUrge": false,
                        "stressLevel": 4,
                        "fatigueLevel": 2,
                        "dailyLifeInterferenceLevel": 3
                    },
                    {
                        "signsAndSymptomsID": 26,
                        "patientID": 15,
                        "hasMotorTics": false,
                        "hasVocalTics": true,
                        "ticSeverityLevel": 5,
                        "hasMuscleTension": false,
                        "hasPremonitoryUrge": true,
                        "stressLevel": 2,
                        "fatigueLevel": 4,
                        "dailyLifeInterferenceLevel": 1
                    }
                ]
            }
            """;
        List<SignsAndSymptoms> questionnaires = patientProtocol.fromJsonGetSignsAndSymptomsQuestionnaires(json);

        assertNotNull(questionnaires);
        assertEquals(2, questionnaires.size());

        // Validate the first questionnaire
        SignsAndSymptoms firstQuestionnaire = questionnaires.get(0);
        assertEquals(25, firstQuestionnaire.getSignsAndSymptomsID());
        assertEquals(15, firstQuestionnaire.getPatientID());
        assertTrue(firstQuestionnaire.getHasMotorTics());
        assertFalse(firstQuestionnaire.getHasVocalTics());
        assertEquals(3, firstQuestionnaire.getTicSeverityLevel());
        assertTrue(firstQuestionnaire.getHasMuscleTension());
        assertFalse(firstQuestionnaire.getHasPremonitoryUrge());
        assertEquals(4, firstQuestionnaire.getStressLevel());
        assertEquals(2, firstQuestionnaire.getFatigueLevel());
        assertEquals(3,
                firstQuestionnaire.getDailyLifeInterferenceLevel());

        // Validate the second questionnaire
        SignsAndSymptoms secondQuestionnaire = questionnaires.get(1);
        assertEquals(26, secondQuestionnaire.getSignsAndSymptomsID());
        assertEquals(15, secondQuestionnaire.getPatientID());
        assertFalse(secondQuestionnaire.getHasMotorTics());
        assertTrue(secondQuestionnaire.getHasVocalTics());
        assertEquals(5, secondQuestionnaire.getTicSeverityLevel());
        assertFalse(secondQuestionnaire.getHasMuscleTension());
        assertTrue(secondQuestionnaire.getHasPremonitoryUrge());
        assertEquals(2, secondQuestionnaire.getStressLevel());
        assertEquals(4, secondQuestionnaire.getFatigueLevel());
        assertEquals(1, secondQuestionnaire.getDailyLifeInterferenceLevel());
    }

    @Test
    void testValidSuccessfulEmptyListResponses() throws PatientProtocolException {
        String monitoringSessionsJson = """
            {
                "type": "RESPONSE",
                "action": "GET_MONITORING_SESSIONS",
                "status": "OK",
                "data": []
            }
            """;

        String doctorsJson = """
            {
                "type": "RESPONSE",
                "action": "GET_DOCTORS",
                "status": "OK",
                "data": []
            }
            """;

        String questionnairesJson = """
            {
                "type": "RESPONSE",
                "action": "GET_SIGNS_AND_SYMPTOMS_QUESTIONNAIRES",
                "status": "OK",
                "data": []
            }
            """;

        List<MonitoringSession> monitoringSessions = patientProtocol.fromJsonGetMonitoringSessions(monitoringSessionsJson);
        List<Doctor> doctors = patientProtocol.fromJsonGetDoctors(doctorsJson);
        List<SignsAndSymptoms> questionnaires = patientProtocol.fromJsonGetSignsAndSymptomsQuestionnaires(questionnairesJson);

        assertNotNull(monitoringSessions);
        assertTrue(monitoringSessions.isEmpty());
        assertNotNull(doctors);
        assertTrue(doctors.isEmpty());
        assertNotNull(questionnaires);
        assertTrue(questionnaires.isEmpty());
    }

    /// TESTS FOR CHECKING VALID UNSUCCESSFUL RESPONSES (correct interpretation ERROR responses, which are valid in our established protocol)
    @Test
    void testValidUnsuccessfulResponsesThrowingIllegalStateException() {
        // Define the actions to be tested
        String[] actions = {
                "USER_REGISTRATION",
                "LOGIN",
                "SUBMIT_SIGNS_AND_SYMPTOMS",
                "SUBMIT_MONITORING_SESSION",
                "GET_MONITORING_SESSIONS",
                "GET_DOCTORS",
                "GET_SIGNS_AND_SYMPTOMS_QUESTIONNAIRES"
        };

        // Generate a response for each action
        for (String action : actions) { // in each iteration, we generate a different JSON response by replacing %s with
            //the current action (we have seen something very similar in courses using Python)
            String json = """
                {
                    "type": "RESPONSE",
                    "action": "%s",
                    "status": "ERROR",
                    "info": "Operation failed"
                }
                """.formatted(action); // this method replaces the formate specifier "%s" with the actual string value for each iteration.
            //It is a placeholder for a string
            IllegalStateException exception = assertThrows(IllegalStateException.class, new Executable() {
                @Override
                public void execute() throws PatientProtocolException {
                    switch (action) { // selects the appropriate method to be tested
                        case "USER_REGISTRATION":
                            patientProtocol.fromJsonUserRegistration(json);
                            break;
                        case "LOGIN":
                            patientProtocol.fromJsonLogin(json);
                            break;
                        case "SUBMIT_SIGNS_AND_SYMPTOMS":
                            patientProtocol.fromJsonSignsAndSymptoms(json);
                            break;
                        case "SUBMIT_MONITORING_SESSION":
                            patientProtocol.fromJsonMonitoringSession(json);
                            break;
                        case "GET_MONITORING_SESSIONS":
                            patientProtocol.fromJsonGetMonitoringSessions(json);
                            break;
                        case "GET_DOCTORS":
                            patientProtocol.fromJsonGetDoctors(json);
                            break;
                        case "GET_SIGNS_AND_SYMPTOMS_QUESTIONNAIRES":
                            patientProtocol.fromJsonGetSignsAndSymptomsQuestionnaires(json);
                            break;
                    }
                }
            }, "Failed for action: " + action);
            assertEquals("Operation failed", exception.getMessage());
        }
    }

    @Test
    void testValidUnsuccessfulResponseWithoutInfo() {
        String json = """
            {
                "type": "RESPONSE",
                "action": "USER_REGISTRATION",
                "status": "ERROR"
            }
            """;
        IllegalStateException exception = assertThrows(IllegalStateException.class, new Executable() {
            @Override
            public void execute() throws PatientProtocolException {
                patientProtocol.fromJsonUserRegistration(json);
            }
        });
        assertEquals("Unknown server error", exception.getMessage());
    }

    @Test
    void testValidUnsuccessfulConfirmationResponses() throws PatientProtocolException {
        String clientRegistrationJson = """
            {
                "type": "RESPONSE",
                "action": "CLIENT_REGISTRATION",
                "status": "ERROR"
            }
            """;

        String chooseDoctorJson = """
            {
                "type": "RESPONSE",
                "action": "CHOOSE_DOCTOR",
                "status": "ERROR"
            }
            """;

        String updatePatientInfoJson = """
            {
                "type": "RESPONSE",
                "action": "UPDATE_PATIENT_INFO",
                "status": "ERROR"
            }
            """;

        assertFalse(patientProtocol.fromJsonClientRegistration(clientRegistrationJson));
        assertFalse(patientProtocol.fromJsonChooseDoctor(chooseDoctorJson));
        assertFalse(patientProtocol.fromJsonUpdatePatientInfo(updatePatientInfoJson));
    }

    @Test
    void testValidUnsuccessfulFromMonitoringResponse() throws PatientProtocolException {
        int[] validBlockIndices = {0, 25, 59};
        for (int blockIndex : validBlockIndices) {
            String json = """
                {
                    "type": "RESPONSE",
                    "action": "SUBMIT_MONITORING",
                    "status": "ERROR",
                    "data": {
                        "blockIndex": %d
                    },
                    "info": "Monitoring block could not be stored"
                }
                """.formatted(blockIndex);

            int failedBlockIndex = patientProtocol.fromJsonMonitoring(json);
            assertEquals(blockIndex, failedBlockIndex);
        }
    }



    /// TESTS FOR CHECKING COMMON PROTOCOL VIOLATIONS, which tests the validations shared by all fromJson() methods
    // NOTE: we use JsonParser because this class allows us to manipulate individual field values without manually
    //rewriting the entire JSON string.
    // JsonParser results useful to manipulate JSON structures in our tests
    @Test
    void testMalformedFromUserRegistrationJsonResponse() {
        String[] invalidResponses = {
                "{\"type\":\"RESPONSE\",",
                "null",
                "[]",
                "25",
                "true",
                "\"hello\""
        };
        for (String invalidJson : invalidResponses) {
            PatientProtocolException exception = assertThrows(PatientProtocolException.class, new Executable() {
                @Override
                public void execute() throws PatientProtocolException {
                    patientProtocol.fromJsonUserRegistration(invalidJson);
                }
            });
            assertEquals(PatientProtocolErrorTypes.MALFORMED_JSON, exception.getErrorType(), "Failed for response: " + invalidJson);
            assertNotNull(exception.getCause());
            assertInstanceOf(com.google.gson.JsonSyntaxException.class, exception.getCause());
        }
    }

    @Test
    void testNullOrEmptyFromJsonRegistrationResponse() {
        String[] invalidResponses = {null, "", "   "}; // NOTE: writing "null" threw a MALFORMED_JSON exception because
        //"null" is a valid JSON representation, but it does not represent a JSON object, which is what we are explicitly requesting
        //Gson to reconstruct within fromJsonUserRegistration()
        for (String invalidJson : invalidResponses) {
            PatientProtocolException exception = assertThrows(PatientProtocolException.class, new Executable() {
                @Override
                public void execute() throws PatientProtocolException {
                    patientProtocol.fromJsonUserRegistration(invalidJson);
                }
            });

            assertEquals(PatientProtocolErrorTypes.NULL_RESPONSE, exception.getErrorType(), "Failed for response: " + invalidJson);
        }
    }

    @Test
    void testInvalidCommonResponseFields() {
        String validJson = """
            {
                "type": "RESPONSE",
                "action": "USER_REGISTRATION",
                "status": "OK",
                "data": {
                    "userID": 15
                }
            }
            """;

        String[] requiredFields = {"type", "action", "status"};
        for (String field : requiredFields) {
            // Reconstruct the original response to make it invalid on purpose
            JsonObject invalidResponse = JsonParser.parseString(validJson).getAsJsonObject(); // we reconstruct the original
            //valid response at the beginning of every iteration because we only want to modify one field at a time
            String[] invalidResponses = new String[5];

            // Missing field
            invalidResponse.remove(field);
            invalidResponses[0] = invalidResponse.toString();

            // Null field
            invalidResponse.add(field, JsonNull.INSTANCE);
            invalidResponses[1] = invalidResponse.toString();

            // JSON object instead of a primitive
            invalidResponse.add(field, new JsonObject());
            invalidResponses[2] = invalidResponse.toString();

            // Number instead of a string
            invalidResponse.addProperty(field, 25);
            invalidResponses[3] = invalidResponse.toString();

            // Boolean instead of a string
            invalidResponse.addProperty(field, true);
            invalidResponses[4] = invalidResponse.toString();

            for (String invalidJson : invalidResponses) {
                PatientProtocolException exception = assertThrows(PatientProtocolException.class, new Executable() {
                    @Override
                    public void execute()
                            throws PatientProtocolException {

                        patientProtocol.fromJsonUserRegistration(invalidJson);
                    }
                });

                assertEquals(PatientProtocolErrorTypes.INVALID_COMMON_FIELD, exception.getErrorType(), "Failed for field: " + field + ", JSON: " + invalidJson);
            }
        }
    }

    @Test
    void testInvalidCommonResponseFieldValues() {
        String validJson = """
            {
                "type": "RESPONSE",
                "action": "USER_REGISTRATION",
                "status": "OK",
                "data": {
                    "userID": 15
                }
            }
            """;
        // We create three arrays to tests these invalid cases:
        // type: REQUEST -> INVALID_RESPONSE_TYPE (the type field value must be RESPONSE when calling any fromJson() methods
        // action: LOGIN -> UNEXPECTED_ACTION (because the method fromJsonUserRegistration expects a USER_REGISTRATION action)
        // status: SUCCESS -> INVALID_RESPONSE_STATUS (because in our protocol, the status can only be OK or ERROR)
        String[] fields = {"type", "action", "status"};
        String[] invalidValues = {"REQUEST", "LOGIN", "SUCCESS"};
        PatientProtocolErrorTypes[] expectedErrorTypes = {PatientProtocolErrorTypes.INVALID_RESPONSE_TYPE, PatientProtocolErrorTypes.UNEXPECTED_ACTION,
                PatientProtocolErrorTypes.INVALID_RESPONSE_STATUS};

        for (int i = 0; i < fields.length; i++) {
            // Reconstruct the original response to make it invalid on purpose
            JsonObject invalidResponse = JsonParser.parseString(validJson).getAsJsonObject(); // We reconstruct the original valid response at the
            //beginning of every iteration because we only want to modify one field at a time
            invalidResponse.addProperty(fields[i], invalidValues[i]); // we modify the corresponding field to make the response invalid
            String invalidJson = invalidResponse.toString(); // we transform the invalid response back into a string so we can pass it as parameter to fromJsonUserRegistration
            //and test its behaviour
            PatientProtocolException exception = assertThrows(PatientProtocolException.class, new Executable() {
                @Override
                public void execute() throws PatientProtocolException {
                    patientProtocol.fromJsonUserRegistration(invalidJson);
                }
            });
            assertEquals(expectedErrorTypes[i], exception.getErrorType(), "Failed for field: " + fields[i]);
        }
    }

    @Test
    void testUnexpectedResponseField() {
        String invalidJson = """
            {
                "type": "RESPONSE",
                "action": "USER_REGISTRATION",
                "status": "OK",
                "data": {
                    "userID": 15
                },
                "unexpectedField": 25
            }
            """;

        PatientProtocolException exception = assertThrows(PatientProtocolException.class, new Executable() {
            @Override
            public void execute() throws PatientProtocolException {
                patientProtocol.fromJsonUserRegistration(invalidJson);
            }
        });

        assertEquals(PatientProtocolErrorTypes.UNEXPECTED_FIELD, exception.getErrorType());
    }

    @Test
    void testMissingOrNullRequiredData() {
        String[] invalidDataFields = {"", ", \"data\": null"}; // NOTE: we use the escape character (\) to include the quotation
        //marks as part of the actual content of the string

        for (String invalidDataField : invalidDataFields) {
            String invalidUserRegistrationJson = """
                {
                    "type": "RESPONSE",
                    "action": "USER_REGISTRATION",
                    "status": "OK"
                    %s
                }
                """.formatted(invalidDataField);

            String invalidMonitoringJson = """
                {
                    "type": "RESPONSE",
                    "action": "SUBMIT_MONITORING",
                    "status": "ERROR"
                    %s
                }
                """.formatted(invalidDataField);

            PatientProtocolException registrationException = assertThrows(PatientProtocolException.class, new Executable() {
                @Override
                public void execute() throws PatientProtocolException {
                    patientProtocol.fromJsonUserRegistration(invalidUserRegistrationJson);
                }
            });

            assertEquals(PatientProtocolErrorTypes.MISSING_DATA, registrationException.getErrorType());

            PatientProtocolException monitoringException = assertThrows(PatientProtocolException.class, new Executable() {
                @Override
                public void execute() throws PatientProtocolException {
                    patientProtocol.fromJsonMonitoring(invalidMonitoringJson);
                }
            });

            assertEquals(PatientProtocolErrorTypes.MISSING_DATA, monitoringException.getErrorType());
        }
    }

    @Test
    void testInvalidOptionalInfoField() {
        String[] invalidInfoValues = {"null", "25", "true", "{}", "[]"};

        for (String invalidInfoValue : invalidInfoValues) {
            String invalidJson = """
                {
                    "type": "RESPONSE",
                    "action": "USER_REGISTRATION",
                    "status": "ERROR",
                    "info": %s
                }
                """.formatted(invalidInfoValue);

            PatientProtocolException exception = assertThrows(PatientProtocolException.class, new Executable() {
                @Override
                public void execute() throws PatientProtocolException {
                    patientProtocol.fromJsonUserRegistration(invalidJson);
                }
            });

            assertEquals(PatientProtocolErrorTypes.INVALID_INFO_FIELD, exception.getErrorType(), "Failed for info: " + invalidInfoValue);
        }
    }


    /// TEST FOR CHECKING INVALID STRUCTURES WITHIN THE "data" FIELD
    @Test
    void testInvalidResponseDataStructures() {
        String invalidUserRegistrationJson = """
            {
                "type": "RESPONSE",
                "action": "USER_REGISTRATION",
                "status": "OK",
                "data": []
            }
            """;

        PatientProtocolException registrationException = assertThrows(PatientProtocolException.class, new Executable() {
            @Override
            public void execute() throws PatientProtocolException {
                patientProtocol.fromJsonUserRegistration(invalidUserRegistrationJson);
            }
        });

        assertEquals(PatientProtocolErrorTypes.INVALID_DATA_STRUCTURE, registrationException.getErrorType());

        String[] invalidDoctorDataValues = {"{}", "25", "[null]", "[25]", "[[]]"};
        for (String invalidDataValue : invalidDoctorDataValues) {
            String invalidDoctorsJson = """
                {
                    "type": "RESPONSE",
                    "action": "GET_DOCTORS",
                    "status": "OK",
                    "data": %s
                }
                """.formatted(invalidDataValue);

            PatientProtocolException doctorsException = assertThrows(PatientProtocolException.class, new Executable() {
                @Override
                public void execute() throws PatientProtocolException {
                    patientProtocol.fromJsonGetDoctors(invalidDoctorsJson);
                }
            });

            assertEquals(PatientProtocolErrorTypes.INVALID_DATA_STRUCTURE, doctorsException.getErrorType(), "Failed for data: " + invalidDataValue);
        }
    }

    /// TESTS FOR CHECKING THE RECEIVED PRIMITIVE VALUES OR OBJECTS FROM THE SERVER
    // NOTE: recall that the main implication of using the fromJson() methods from Gson is that they reconstruct Java objects without using
    //our internal constructors, in which several guard clauses are declared to preserve the integrity of the objects. Therefore, when calling fromJson(),
    //we have to perform those guard clauses explicitly
    @Test
    void testValidUserIDBoundaries() throws PatientProtocolException {
        int[] validIDs = {1, Integer.MAX_VALUE};

        for (int expectedID : validIDs) {
            String json = """
                {
                    "type": "RESPONSE",
                    "action": "USER_REGISTRATION",
                    "status": "OK",
                    "data": {
                        "userID": %d
                    }
                }
                """.formatted(expectedID);

            int userID = patientProtocol.fromJsonUserRegistration(json);
            assertEquals(expectedID, userID);
        }
    }

    @Test
    void testMissingOrInvalidIntegerField() {
        String[] invalidDataValues = {
                "{}",
                "{\"userID\": null}",
                "{\"userID\": \"15\"}",
                "{\"userID\": true}",
                "{\"userID\": 15.5}",
                "{\"userID\": 2147483648}",
                "{\"userID\": 0}",
                "{\"userID\": -1}"
        };

        for (String invalidDataValue : invalidDataValues) {
            String invalidJson = """
                {
                    "type": "RESPONSE",
                    "action": "USER_REGISTRATION",
                    "status": "OK",
                    "data": %s
                }
                """.formatted(invalidDataValue);

            PatientProtocolException exception = assertThrows(PatientProtocolException.class, new Executable() {
                @Override
                public void execute() throws PatientProtocolException {
                    patientProtocol.fromJsonUserRegistration(invalidJson);
                }
            });

            assertEquals(PatientProtocolErrorTypes.INVALID_INTEGER_FIELD, exception.getErrorType(), "Failed for data: " + invalidDataValue);
        }
    }

    @Test
    void testMissingOrInvalidStringField() {
        String validJson = """
            {
                "type": "RESPONSE",
                "action": "LOGIN",
                "status": "OK",
                "data": {
                    "patientID": 15,
                    "assignedDoctorID": 7,
                    "name": "Rosi",
                    "surname": "Gonzalez",
                    "email": "rosigonzalez@example.com",
                    "phoneNumber": "612345678",
                    "dateOfBirth": "1940-02-15",
                    "gender": "FEMALE",
                    "monitoringSessionList": []
                }
            }
            """;

        JsonObject invalidResponse = JsonParser.parseString(validJson).getAsJsonObject(); // we reconstruct the original
        //valid response to convert it into an invalid response on purpose
        JsonObject invalidDataObject = invalidResponse.getAsJsonObject("data");
        String[] invalidResponses = new String[6];

        // We force invalid responses to test our fromJsonLogin() method behaviour
        // Missing field
        invalidDataObject.remove("name");
        invalidResponses[0] = invalidResponse.toString();

        // Null field
        invalidDataObject.add("name", JsonNull.INSTANCE);
        invalidResponses[1] = invalidResponse.toString();

        // Number instead of a string
        invalidDataObject.addProperty("name", 25);
        invalidResponses[2] = invalidResponse.toString();

        // Boolean instead of a string
        invalidDataObject.addProperty("name", true);
        invalidResponses[3] = invalidResponse.toString();

        // Empty string
        invalidDataObject.addProperty("name", "");
        invalidResponses[4] = invalidResponse.toString();

        // Blank string
        invalidDataObject.addProperty("name", "   ");
        invalidResponses[5] = invalidResponse.toString();

        for (String invalidJson : invalidResponses) {
            PatientProtocolException exception = assertThrows(PatientProtocolException.class, new Executable() {
                @Override
                public void execute() throws PatientProtocolException {
                    patientProtocol.fromJsonLogin(invalidJson);
                }
            });

            assertEquals(PatientProtocolErrorTypes.INVALID_STRING_FIELD, exception.getErrorType(), "Failed for response: " + invalidJson);
        }
    }

    @Test
    void testMissingOrInvalidBooleanField() {
        String validJson = """
            {
                "type": "RESPONSE",
                "action": "GET_SIGNS_AND_SYMPTOMS_QUESTIONNAIRES",
                "status": "OK",
                "data": [
                    {
                        "signsAndSymptomsID": 25,
                        "patientID": 15,
                        "hasMotorTics": true,
                        "hasVocalTics": false,
                        "ticSeverityLevel": 3,
                        "hasMuscleTension": true,
                        "hasPremonitoryUrge": false,
                        "stressLevel": 4,
                        "fatigueLevel": 2,
                        "dailyLifeInterferenceLevel": 3
                    }
                ]
            }
            """; // NOTE: the signs ans symptoms questionnaire is inside a JsonArray within the "data" field

        JsonObject invalidResponse = JsonParser.parseString(validJson).getAsJsonObject(); // we reconstruct the original
        //valid response to convert it into an invalid response on purpose
        JsonObject invalidQuestionnaire = invalidResponse.getAsJsonArray("data").get(0).getAsJsonObject();
        String[] invalidResponses = new String[5];

        // We force an invalid signs and symptoms questionnaire array by performing several operations
        // Missing field
        invalidQuestionnaire.remove("hasMotorTics");
        invalidResponses[0] = invalidResponse.toString();

        // Null field
        invalidQuestionnaire.add("hasMotorTics", JsonNull.INSTANCE);
        invalidResponses[1] = invalidResponse.toString();

        // String instead of a boolean
        invalidQuestionnaire.addProperty("hasMotorTics", "true");
        invalidResponses[2] = invalidResponse.toString();

        // Number instead of a boolean
        invalidQuestionnaire.addProperty("hasMotorTics", 1);
        invalidResponses[3] = invalidResponse.toString();

        // Object instead of a boolean
        invalidQuestionnaire.add("hasMotorTics", new JsonObject());
        invalidResponses[4] = invalidResponse.toString();

        for (String invalidJson : invalidResponses) {
            PatientProtocolException exception = assertThrows(PatientProtocolException.class, new Executable() {
                @Override
                public void execute() throws PatientProtocolException {
                    patientProtocol.fromJsonGetSignsAndSymptomsQuestionnaires(invalidJson);
                }
            });

            assertEquals(PatientProtocolErrorTypes.INVALID_BOOLEAN_FIELD, exception.getErrorType(), "Failed for response: " + invalidJson);
        }
    }

    @Test
    void testAssignedDoctorIDBoundaries() throws PatientProtocolException {
        String validJson = """
            {
                "type": "RESPONSE",
                "action": "LOGIN",
                "status": "OK",
                "data": {
                    "patientID": 15,
                    "assignedDoctorID": %d,
                    "name": "Rosi",
                    "surname": "Gonzalez",
                    "email": "rosigonzalez@example.com",
                    "phoneNumber": "612345678",
                    "dateOfBirth": "1940-02-15",
                    "gender": "FEMALE",
                    "monitoringSessionList": []
                }
            }
            """;

        // Valid boundaries
        int[] validIDs = {-1, 1, Integer.MAX_VALUE};
        for (int doctorID : validIDs) {
            String json = validJson.formatted(doctorID);
            Patient patient = patientProtocol.fromJsonLogin(json);
            assertEquals(doctorID, patient.getAssignedDoctorID());
        }

        // Invalid boundaries
        int[] invalidIDs = {-2, 0};
        PatientProtocolErrorTypes[] expectedErrorTypes = {PatientProtocolErrorTypes.INVALID_INTEGER_FIELD, PatientProtocolErrorTypes.INVALID_FIELD_VALUE};
        for (int i = 0; i < invalidIDs.length; i++) {
            String invalidJson = validJson.formatted(invalidIDs[i]);
            PatientProtocolException exception = assertThrows(PatientProtocolException.class, new Executable() {
                @Override
                public void execute() throws PatientProtocolException {
                    patientProtocol.fromJsonLogin(invalidJson);
                }
            });

            assertEquals(expectedErrorTypes[i], exception.getErrorType(), "Failed for assignedDoctorID: " + invalidIDs[i]);
        }
    }

    @Test
    void testInvalidPatientMonitoringSessionList() {
        String validJson = """
            {
                "type": "RESPONSE",
                "action": "LOGIN",
                "status": "OK",
                "data": {
                    "patientID": 15,
                    "assignedDoctorID": 7,
                    "name": "Juan Antonio",
                    "surname": "Gomez",
                    "email": "juanan@example.com",
                    "phoneNumber": "612345678",
                    "dateOfBirth": "1970-01-28",
                    "gender": "MALE",
                    "monitoringSessionList": []
                }
            }
            """;

        JsonObject invalidResponse = JsonParser.parseString(validJson).getAsJsonObject(); // we reconstruct the original
        //valid response to convert it into an invalid response on purpose
        JsonObject invalidDataObject = invalidResponse.getAsJsonObject("data");

        // We force invalid values within the "data2 field to test our fromJsonLogin() behaviour
        String[] invalidResponses = new String[3];
        invalidDataObject.remove("monitoringSessionList");
        invalidResponses[0] = invalidResponse.toString();
        invalidDataObject.add("monitoringSessionList", JsonNull.INSTANCE);
        invalidResponses[1] = invalidResponse.toString();
        invalidDataObject.add("monitoringSessionList", new JsonObject());
        invalidResponses[2] = invalidResponse.toString();

        for (String invalidJson : invalidResponses) {
            PatientProtocolException exception = assertThrows(PatientProtocolException.class, new Executable() {
                @Override
                public void execute() throws PatientProtocolException {
                    patientProtocol.fromJsonLogin(invalidJson);
                }
            });

            assertEquals(PatientProtocolErrorTypes.INVALID_DATA_STRUCTURE, exception.getErrorType());
        }
    }

    @Test
    void testInvalidMonitoringBlockIndices() {
        int[] invalidBlockIndices = {-1, 60};
        for (int blockIndex : invalidBlockIndices) {
            String invalidJson = """
                {
                    "type": "RESPONSE",
                    "action": "SUBMIT_MONITORING",
                    "status": "ERROR",
                    "data": {
                        "blockIndex": %d
                    }
                }
                """.formatted(blockIndex);

            PatientProtocolException exception = assertThrows(PatientProtocolException.class, new Executable() {
                @Override
                public void execute() throws PatientProtocolException {
                    patientProtocol.fromJsonMonitoring(invalidJson);
                }
            });

            assertEquals(PatientProtocolErrorTypes.INVALID_INTEGER_FIELD, exception.getErrorType(), "Failed for blockIndex: " + blockIndex);
        }
    }

    @Test
    void testUnapprovedDoctorInGetDoctorsResponse() {
        String invalidJson = """
            {
                "type": "RESPONSE",
                "action": "GET_DOCTORS",
                "status": "OK",
                "data": [
                    {
                        "doctorID": 7,
                        "name": "Maria",
                        "surname": "Lopez",
                        "email": "maria@example.com",
                        "doctorSpecialty": "NEUROLOGY",
                        "gender": "FEMALE",
                        "status": "PENDING_APPROVAL"
                    }
                ]
            }
            """;

        PatientProtocolException exception = assertThrows(PatientProtocolException.class, new Executable() {
            @Override
            public void execute() throws PatientProtocolException {
                patientProtocol.fromJsonGetDoctors(invalidJson);
            }
        });

        assertEquals(PatientProtocolErrorTypes.INVALID_FIELD_VALUE, exception.getErrorType());
    }

    @Test
    void testQuestionnaireLevelBoundaries() throws PatientProtocolException {
        String validJson = """
            {
                "type": "RESPONSE",
                "action": "GET_SIGNS_AND_SYMPTOMS_QUESTIONNAIRES",
                "status": "OK",
                "data": [
                    {
                        "signsAndSymptomsID": 25,
                        "patientID": 15,
                        "hasMotorTics": true,
                        "hasVocalTics": false,
                        "ticSeverityLevel": 3,
                        "hasMuscleTension": true,
                        "hasPremonitoryUrge": false,
                        "stressLevel": 3,
                        "fatigueLevel": 3,
                        "dailyLifeInterferenceLevel": 3
                    }
                ]
            }
            """;

        String[] levelFields = {"ticSeverityLevel", "stressLevel", "fatigueLevel", "dailyLifeInterferenceLevel"};

        // CASE 1: Valid boundaries
        int[] validLevels = {1, 5};
        for (int level : validLevels) {
            JsonObject response = JsonParser.parseString(validJson).getAsJsonObject();
            JsonObject questionnaire = response.getAsJsonArray("data").get(0).getAsJsonObject();

            for (String field : levelFields) {
                questionnaire.addProperty(field, level);
            }

            List<SignsAndSymptoms> questionnaires = patientProtocol.fromJsonGetSignsAndSymptomsQuestionnaires(response.toString());
            assertEquals(1, questionnaires.size());
            SignsAndSymptoms result = questionnaires.get(0);

            assertEquals(level, result.getTicSeverityLevel());
            assertEquals(level, result.getStressLevel());
            assertEquals(level, result.getFatigueLevel());
            assertEquals(level, result.getDailyLifeInterferenceLevel());
        }

        // CASE 2: Invalid boundaries
        int[] invalidLevels = {0, 6};
        for (String invalidField : levelFields) {
            for (int invalidLevel : invalidLevels) {
                JsonObject invalidResponse = JsonParser.parseString(validJson).getAsJsonObject();
                JsonObject invalidQuestionnaire = invalidResponse.getAsJsonArray("data").get(0).getAsJsonObject();
                invalidQuestionnaire.addProperty(invalidField, invalidLevel);

                String invalidJson = invalidResponse.toString();
                PatientProtocolException exception = assertThrows(PatientProtocolException.class, new Executable() {
                    @Override
                    public void execute() throws PatientProtocolException {
                        patientProtocol.fromJsonGetSignsAndSymptomsQuestionnaires(invalidJson);
                    }
                });

                assertEquals(PatientProtocolErrorTypes.INVALID_INTEGER_FIELD, exception.getErrorType(), "Failed for field: " + invalidField + ", level: " + invalidLevel);
            }
        }
    }
}
