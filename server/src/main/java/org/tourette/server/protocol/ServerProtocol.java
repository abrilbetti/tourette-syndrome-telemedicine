package org.tourette.server.protocol;

import com.google.gson.*;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;

import org.tourette.common.exceptions.StorageException;
import org.tourette.common.model.*;
import org.tourette.common.model.enums.AccountStatus;
import org.tourette.common.model.enums.Role;
import org.tourette.server.serverJDBC.*;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;


/**
 * Defines the server-side application communication protocol.
 * This class is responsible for deserializing incoming JSON requests from the client and serializing outgoing responses
 * into JSON.
 */
public class ServerProtocol {

    private final Gson gson;

    // One field per manager classes
    private final UserManagerJDBC userMan;
    private final PatientManagerJDBC patientMan;
    private final DoctorManagerJDBC doctorMan;
    private final MonitoringSessionManagerJDBC sessionMan;
    private final SignsAndSymptomsManagerJDBC signMan;

    // Message types
    public static final String REQUEST = "REQUEST";
    public static final String RESPONSE = "RESPONSE";

    // Request actions
    public static final String LOGIN = "LOGIN";
    public static final String SUBMIT_SIGNS_AND_SYMPTOMS = "SUBMIT_SIGNS_AND_SYMPTOMS";
    public static final String SUBMIT_MONITORING = "SUBMIT_MONITORING";
    public static final String CREATE_MONITORING_SESSION = "CREATE_MONITORING_SESSION";
    public static final String UPDATE_MONITORING_SESSION = "UPDATE_MONITORING_SESSION";
    public static final String GET_MONITORING_SESSIONS = "GET_MONITORING_SESSIONS";
    public static final String GET_DOCTORS = "GET_DOCTORS";
    public static final String SET_PATIENT_INFO = "SET_PATIENT_INFO";
    public static final String GET_SIGNS_AND_SYMPTOMS = "GET_SIGNS_AND_SYMPTOMS";

    // Response statuses from the server
    public static final String OK = "OK";
    public static final String ERROR = "ERROR";
    public static final int SUCCESSFUL_SUBMISSION = -1;

    // Monitoring submission configuration
    private static final int TOTAL_FRAMES = 60000;
    private static final int FRAMES_PER_BLOCK = 1000;
    private static final int TOTAL_BLOCKS = TOTAL_FRAMES / FRAMES_PER_BLOCK;

    /*
     * NOTES:
     * A JSON response containing ERROR is not a communication exception, it is a response from the server that
     * PatientProtocol interprets.
     * We followed this logic: one serialization method per request action and one deserialization method per response action.
     * All serialization methods return String, representing the JSON message sent to the server.
     * All deserialization methods return the actual information needed: Patient, int, boolean, List<...>.
     * Server errors are handled consistently: methods returning objects or IDs throw an exception when the server returns "ERROR";
     * confirmation-only methods return "false" for "ERROR". The PatientController decides which messages to display in the GUI.
     *
     * ServerProtocol mirrors PatientProtocol's JSON contract: REQUEST/RESPONSE envelopes, action strings, OK/ERROR statuses, "data" on
     * success, and "info" on ERROR.
     * Each action handler validates the incoming REQUEST, extracts the fields/objects needed,
     * calls the appropriate manager method, and returns a serialized RESPONSE JSON string.
     * Any validation, parsing, or manager failure is caught and serialized as an ERROR response
     * so the client can handle it cleanly without dropping the socket connection.
     * */

    /// Gson: provides methods for converting Java objects to JSON and JSON to Java objects
    /// JsonElement: the general representation of any JSON value. Allows our helper methods in this class to accept different
    ///types of request data. Thus applying polymorphism.
    /// JsonObject: a JSON object containing key-value pairs. It represents the patient's structured requests and server's responses


    /**
     * Constructor that initializes Gson with support for LocalDateTime and LocalDate.
     * Since Gson does not provide built-in serialization support for LocalDateTime nor LocalDate.
     */
    public ServerProtocol(UserManagerJDBC userMan, PatientManagerJDBC patientMan, DoctorManagerJDBC doctorMan,
                          MonitoringSessionManagerJDBC sessionMan, SignsAndSymptomsManagerJDBC signMan) {

        // An illegal argument is thrown if any of the managers is null
        if(userMan == null || patientMan == null || doctorMan == null || sessionMan == null || signMan == null) {
            throw new IllegalArgumentException();
        }
        // Initialise the managers
        this.userMan = userMan;
        this.patientMan = patientMan;
        this.doctorMan = doctorMan;
        this.sessionMan = sessionMan;
        this.signMan = signMan;


        GsonBuilder gsonBuilder = new GsonBuilder();

        gsonBuilder.registerTypeAdapter(LocalDateTime.class, new TypeAdapter<LocalDateTime>() { // <-- Opening brace starts a hidden subclass!
            @Override
            public void write(JsonWriter out, LocalDateTime value) throws IOException {
                out.value(value.toString());
            }

            @Override
            public LocalDateTime read(JsonReader in) throws IOException {
                return LocalDateTime.parse(in.nextString());
            }
        }.nullSafe());

        gsonBuilder.registerTypeAdapter(LocalDate.class, new TypeAdapter<LocalDate>() {
            @Override
            public void write(JsonWriter out, LocalDate value) throws IOException {
                out.value(value.toString());
            }

            @Override
            public LocalDate read(JsonReader in) throws IOException {
                return LocalDate.parse(in.nextString());
            }
        }.nullSafe());

        this.gson = gsonBuilder.create();
    }

    /**
     * Method that reads an incoming JSON request string, validates that it is a properly formed REQUEST envelope, and
     * returns the "action" name. This method calls parseRequestEnvelope(json) to verify that the receives JSON String is
     * not null and that it contains a "type", "action" and "type".
     * @param json JSON string which will be checked in the method.
     * @return the "action" name associated to the received JSON String.
     */
    public String parseAction(String json) {
        JsonObject request = parseRequestEnvelope(json);
        return request.get("action").getAsString();
    }

    // Login Serialization and Deserialization

    /**
     * Deserializes the incoming LOGIN request, authenticates via the manager, and returns the retrieved Patient
     * (or throws/handles failure).
     */
    public JsonObject deserializeLogin(String json) {
        JsonObject data = extractRequestDataObject(json, LOGIN);

        if (!data.has("username") || data.get("username").isJsonNull()
                || !data.has("password") || data.get("password").isJsonNull()) {
            throw new IllegalArgumentException("Username and password are required");
        }

        String username = data.get("username").getAsString();
        String password = data.get("password").getAsString();

        if (username.isBlank() || password.isBlank()) {
            throw new IllegalArgumentException("Username and password cannot be blank");
        }

        // I call the manager methods to retrieve the registered user
        try {
            User user = userMan.getUserByUsername(username);
            if (user == null || !password.equals(user.getPassword())) {
                throw new IllegalArgumentException("Invalid username or password");
            }

            if (user.getRole() == null) {
                throw new IllegalStateException("User has no assigned role");
            }

            JsonObject accountJson;
            if (user.getRole() == Role.DOCTOR) {
                if (user.getUserID() == null) {
                    throw new IllegalStateException("Doctor user is missing a userID");
                }
                Doctor doctor = doctorMan.getDoctorByUserId(user.getUserID());
                if (doctor == null) {
                    throw new IllegalStateException("Doctor profile not found for userID: " + user.getUserID());
                }
                accountJson = gson.toJsonTree(doctor).getAsJsonObject();
            } else if (user.getRole() == Role.PATIENT) {
                if (user.getUserID() == null) {
                    throw new IllegalStateException("Patient user is missing a userID");
                }
                Patient patient = patientMan.getPatientByUserId(user.getUserID());
                if (patient == null) {
                    throw new IllegalStateException("Patient profile not found for userID: " + user.getUserID());
                }
                accountJson = gson.toJsonTree(patient).getAsJsonObject();
            } else {
                accountJson = gson.toJsonTree(user).getAsJsonObject();
            }

            accountJson.addProperty("role", user.getRole().name());
            return accountJson;
        } catch (StorageException e) {
            throw new IllegalStateException("Failed to retrieve user during login", e);
        }
    }

    /**
     * Serializes the outgoing LOGIN response containing the authenticated account JsonObject (or an ERROR response if
     * accountJson is null).
     */
    public String serializeLogin(JsonObject accountJson) {
        if (accountJson == null) {
            return serializeErrorResponse(LOGIN, "Invalid username or password");
        }
        return serializeSuccessResponse(LOGIN, accountJson);
    }


    // Submit Signs and Symptoms: Serialization and Deserialization

    /**
     * Deserializes the incoming SUBMIT_SIGNS_AND_SYMPTOMS request and persists it via the manager, returning the generated signsAndSymptomsID.
     */
    public int deserializeSignsAndSymptoms(String json) {
        JsonElement data = extractRequestData(json, SUBMIT_SIGNS_AND_SYMPTOMS);
        SignsAndSymptoms questionnaire = gson.fromJson(data, SignsAndSymptoms.class);

        Objects.requireNonNull(questionnaire, "The questionnaire cannot be null");

        try {
            boolean inserted = signMan.insertSignsAndSymptoms(questionnaire);
            if (!inserted) {
                throw new IllegalStateException("Failed to insert signs and symptoms questionnaire");
            }

            int generatedId = questionnaire.getSignsAndSymptomsID();
            if (generatedId <= 0) {
                throw new IllegalStateException("Invalid signs and symptoms ID");
            }
            return generatedId;
        } catch (StorageException e) {
            throw new IllegalStateException("Failed to save signs and symptoms questionnaire", e);
        }
    }


    /**
     * Serializes the outgoing SUBMIT_SIGNS_AND_SYMPTOMS response with the generated ID (or an ERROR).
     */
    public String serializeSignsAndSymptoms(int signsAndSymptomsID) {
        if (signsAndSymptomsID <= 0) {
            return serializeErrorResponse(SUBMIT_SIGNS_AND_SYMPTOMS, "Failed to save signs and symptoms");
        }
        JsonObject data = new JsonObject();
        data.addProperty("signsAndSymptomsID", signsAndSymptomsID);
        return serializeSuccessResponse(SUBMIT_SIGNS_AND_SYMPTOMS, data);
    }



    // Submit Monitoring: Serialization and Deserialization methods

    /**
     * Deserializes one block of SUBMIT_MONITORING frames and persists it via monitoring session manager.
     * Returns SUCCESSFUL_SUBMISSION (-1) if stored successfully, or the failed blockIndex.
     */
    public int deserializeMonitoring(String json) {
        int blockIndex = -1;
        try {
            JsonObject data = extractRequestDataObject(json, SUBMIT_MONITORING);

            if (!data.has("monitoringSessionID") || data.get("monitoringSessionID").isJsonNull()) {
                throw new IllegalArgumentException("The monitoring session ID is required");
            }
            if (!data.has("samplingFrequency") || data.get("samplingFrequency").isJsonNull()) {
                throw new IllegalArgumentException("The sampling frequency is required");
            }
            if (!data.has("channelsToAcquire") || !data.get("channelsToAcquire").isJsonArray()) {
                throw new IllegalArgumentException("The channelsToAcquire array is required");
            }
            if (!data.has("blockIndex") || data.get("blockIndex").isJsonNull()) {
                throw new IllegalArgumentException("The blockIndex is required");
            }
            if (!data.has("totalBlocks") || data.get("totalBlocks").isJsonNull()) {
                throw new IllegalArgumentException("The totalBlocks count is required");
            }
            if (!data.has("frames") || !data.get("frames").isJsonArray()) {
                throw new IllegalArgumentException("The frames array is required");
            }

            int monitoringSessionID = data.get("monitoringSessionID").getAsBigDecimal().intValueExact();
            int samplingFrequency = data.get("samplingFrequency").getAsBigDecimal().intValueExact();
            int[] channelsToAcquire = gson.fromJson(data.get("channelsToAcquire"), int[].class);
            blockIndex = data.get("blockIndex").getAsBigDecimal().intValueExact();
            int totalBlocks = data.get("totalBlocks").getAsBigDecimal().intValueExact();

            if (monitoringSessionID <= 0) {
                throw new IllegalArgumentException("The monitoring session ID must be positive");
            }
            if (samplingFrequency != 100) {
                throw new IllegalArgumentException("The sampling frequency must be 100 Hz");
            }
            if (blockIndex < 0 || blockIndex >= TOTAL_BLOCKS) {
                throw new IllegalArgumentException("Invalid monitoring block index");
            }
            if (totalBlocks != TOTAL_BLOCKS) {
                throw new IllegalArgumentException("Unexpected totalBlocks count");
            }

            JsonArray framesArray = data.getAsJsonArray("frames");
            List<int[]> frames = new ArrayList<>(framesArray.size());
            for (JsonElement frameElement : framesArray) {
                int[] samples = gson.fromJson(frameElement, int[].class);
                frames.add(samples);
            }

            // TODO: Call file creator class and store this data in the files. NOT IN THE DB
            // sessionMan.appendSignalBlock(monitoringSessionID, samplingFrequency, channelsToAcquire, blockIndex, frames);

            return SUCCESSFUL_SUBMISSION;
        } catch (Exception e) {
            if (blockIndex >= 0 && blockIndex < TOTAL_BLOCKS) {
                return blockIndex;
            }
            throw new IllegalStateException("Failed to process monitoring block: " + e.getMessage(), e);
        }
    }

    /**
     * Serializes the outgoing SUBMIT_MONITORING response.
     * Pass SUCCESSFUL_SUBMISSION (-1) for OK, or a valid blockIndex (0..TOTAL_BLOCKS-1) for ERROR.
     */
    public String serializeMonitoring(int resultBlockIndex) {
        if (resultBlockIndex == SUCCESSFUL_SUBMISSION) {
            // if the obtained block index is -1, just like the established successful submission, then we return a successful response
            return serializeSuccessResponse(SUBMIT_MONITORING, null);
        }
        JsonObject data = new JsonObject();
        data.addProperty("blockIndex", resultBlockIndex);

        // if the obtained block index is not -1, unlike the established successful submission, then we return an error response
        return serializeResponse(SUBMIT_MONITORING, ERROR, "Failed to store monitoring block " + resultBlockIndex, data);
    }



    // Get Monitoring Sessions: Serialize and Deserialize methods

    /**
     * Deserializes the incoming GET_MONITORING_SESSIONS request and retrieves the patient's sessions.
     */
    public List<MonitoringSession> deserializeGetMonitoringSessions(String json) {
        JsonObject data = extractRequestDataObject(json, GET_MONITORING_SESSIONS);

        if (!data.has("patientID") || data.get("patientID").isJsonNull()) {
            throw new IllegalArgumentException("The patientID is required");
        }

        int patientID = data.get("patientID").getAsBigDecimal().intValueExact();
        if (patientID <= 0) {
            throw new IllegalArgumentException("The patientID must be positive");
        }

        try {
            // We call the manager method that retrieves a list of MonitoringSession objects associated to the patient ID
            return sessionMan.getMonitoringSessionsByPatientId(patientID);

        } catch (Exception e) {
            throw new IllegalStateException("Failed to retrieve monitoring sessions", e);
        }
    }

    /**
     * Serializes the outgoing GET_MONITORING_SESSIONS response.
     */
    public String serializeGetMonitoringSessions(List<MonitoringSession> sessionsData) {
        if (sessionsData == null) {
            return serializeErrorResponse(GET_MONITORING_SESSIONS, "No monitoring sessions data available");
        }
        return serializeSuccessResponse(GET_MONITORING_SESSIONS, gson.toJsonTree(sessionsData));
    }


    // Get Doctors: Serialization and Deserialization methods

    /**
     * Deserializes the incoming FIND_DOCTORS request and retrieves matching doctors via doctorMan.
     */
    public List<Doctor> deserializeGetDoctors(String json) {
        JsonObject data = extractRequestDataObject(json, FIND_DOCTORS);

        try {
            // We call the doctor manager method that receives a status by parameter and returns a list of all the doctors with that status
            return doctorMan.getListOfDoctorsByStatus(AccountStatus.APPROVED);

        } catch (Exception e) {
            throw new IllegalStateException("Failed to retrieve doctors", e);
        }
    }

    /**
     * Serializes the outgoing FIND_DOCTORS response containing the list of doctors.
     */
    public String serializeGetDoctors(List<Doctor> doctors) {
        if (doctors == null) {
            return serializeErrorResponse(FIND_DOCTORS, "No doctors data available");
        }
        return serializeSuccessResponse(FIND_DOCTORS, gson.toJsonTree(doctors));
    }



    // Set Patient's Info: Serialize and Deserialize methods

    /**
     * Deserializes the incoming SET_PATIENT_INFO request and updates the patient via patientMan.
     * Returns true if updated successfully, false otherwise.
     */
//    public boolean deserializeSetPatientInfo(String json) {
//        JsonElement data = extractRequestData(json, SET_PATIENT_INFO);
//        Patient patient = gson.fromJson(data, Patient.class);
//
//        Objects.requireNonNull(patient, "The patient information cannot be null");
//
//        try {
//            // TODO: Call your patientMan update method
//            return patientMan.updatePatient(patient);
//            return false;
//        } catch (StorageException e) {
//            throw new IllegalStateException("Failed to update patient information", e);
//        }
//    }

//    /**
//     * Serializes the outgoing SET_PATIENT_INFO confirmation response.
//     */
//    public String serializeSetPatientInfo(boolean updated) {
//        if (!updated) {
//            return serializeErrorResponse(SET_PATIENT_INFO, "Failed to update patient information");
//        }
//        return serializeSuccessResponse(SET_PATIENT_INFO, null);
//    }



    // Get Signs and Symptoms: Serialize and Deserialize methods

    /**
     * Deserializes the incoming GET_SIGNS_AND_SYMPTOMS request and retrieves records via the Signs and Symptoms Manager.
     */
    public List<SignsAndSymptoms> deserializeGetSignsAndSymptoms(String json) {
        JsonObject data = extractRequestDataObject(json, GET_SIGNS_AND_SYMPTOMS);

        if (!data.has("patientID") || data.get("patientID").isJsonNull()) {
            throw new IllegalArgumentException("The patientID is required");
        }

        int patientID = data.get("patientID").getAsBigDecimal().intValueExact();
        if (patientID <= 0) {
            throw new IllegalArgumentException("The patientID must be positive");
        }

        try {
            // We call the Signs and Symptoms Manager method that returns the list of SignsAndSymptoms associated to the patient with the retrieved ID
            return signMan.getSignsAndSymptomsByPatientId(patientID);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to retrieve signs and symptoms", e);
        }
    }

    /**
     * Serializes the outgoing GET_SIGNS_AND_SYMPTOMS response.
     */
    public String serializeGetSignsAndSymptoms(List<SignsAndSymptoms> signsData) {
        if (signsData == null) {
            return serializeErrorResponse(GET_SIGNS_AND_SYMPTOMS, "No signs and symptoms data available");
        }
        return serializeSuccessResponse(GET_SIGNS_AND_SYMPTOMS, gson.toJsonTree(signsData));
    }



    // Helper methods
    
    /**
     * Method that receives a JSON String and validates its outer "envelope" (its top-level message structure). Finally,
     * the method returns the received JSON as a JsonObject (throwing a JsonParseException if the text isn't valid JSON,
     * or IllegalStateException if the top-level JSON isn't as expected.
     * @param json raw JSON request string received from the client
     * @return a JsonObject
     */
    private JsonObject parseRequestEnvelope(String json) {
        Objects.requireNonNull(json, "The client request cannot be null");

        JsonObject request = JsonParser.parseString(json).getAsJsonObject();
        // If any of action or type are null or not present in the request, an IllegalArgumentException is thrown
        if (!request.has("type") || request.get("type").isJsonNull()
                || !request.has("action") || request.get("action").isJsonNull()) {
            throw new IllegalArgumentException("Malformed client request: missing 'type' or 'action'");
        }

        // We store the "type"  contained within the received String in a String type
        String type = request.get("type").getAsString();
        if (!REQUEST.equals(type)) {
            // If the "type" of the received JSON is not REQUEST, we throw an IllegalArgumentException
            throw new IllegalArgumentException("Invalid request type: " + type);
        }
        // We return the JsonObject
        return request;
    }

    /**
     * Helper method that extracts and validates the "data" element for an expected request action.
     */
    private JsonElement extractRequestData(String json, String expectedAction) {
        JsonObject request = parseRequestEnvelope(json);

        String action = request.get("action").getAsString();
        if (!expectedAction.equals(action)) {
            throw new IllegalArgumentException("Unexpected request action: " + action);
        }
        if (!request.has("data") || request.get("data").isJsonNull()) {
            throw new IllegalArgumentException("The request does not contain data");
        }

        return request.get("data");
    }

    /**
     * Helper method that extracts and validates that the "data" payload for an expected action is a JsonObject.
     */
    private JsonObject extractRequestDataObject(String json, String expectedAction) {
        JsonElement data = extractRequestData(json, expectedAction);
        if (!data.isJsonObject()) {
            throw new IllegalArgumentException("The request data must be a JSON object");
        }
        return data.getAsJsonObject();
    }

    /**
     * Method that builds a successful RESPONSE JSON message.
     */
    private String serializeSuccessResponse(String action, JsonElement data) {
        return serializeResponse(action, OK, null, data);
    }

    /**
     * Method that builds an ERROR RESPONSE JSON message with an explanatory info field.
     */
    private String serializeErrorResponse(String action, String errorInfo) {
        String info = (errorInfo == null || errorInfo.isBlank()) ? "Unknown server error" : errorInfo;
        return serializeResponse(action, ERROR, info, null);
    }

    /**
     * Method that builds the common JSON response structure.
     */
    private String serializeResponse(String action, String status, String info, JsonElement data) {
        Objects.requireNonNull(action, "Action cannot be null");
        Objects.requireNonNull(status, "Status cannot be null");

        if (!OK.equals(status) && !ERROR.equals(status)) {
            throw new IllegalArgumentException("Unknown response status: " + status);
        }

        JsonObject response = new JsonObject();
        response.addProperty("type", RESPONSE);
        response.addProperty("action", action);
        response.addProperty("status", status);

        if (info != null) {
            response.addProperty("info", info);
        }
        if (data != null && !data.isJsonNull()) {
            response.add("data", data);
        }

        return gson.toJson(response);
    }
}