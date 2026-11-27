package patient.infrastructure.protocol;

import com.google.gson.*;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;
import patient.model.*;
import patient.model.enums.AccountStatus;
import patient.model.enums.MonitoringState;
import patient.infrastructure.bitalino.Frame;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Defines the patient-side application communication protocol.
 * This class is responsible for serializing outgoing requests into JSON and for deserializing incoming JSON responses
 * from the server.
 */
public class PatientProtocol {
    private final Gson gson;

    // Message types
    public static final String REQUEST = "REQUEST";
    public static final String RESPONSE = "RESPONSE";

    // Request actions
    public static final String USER_REGISTRATION = "USER_REGISTRATION";
    public static final String CLIENT_REGISTRATION = "CLIENT_REGISTRATION";
    public static final String LOGIN = "LOGIN";
    public static final String SUBMIT_SIGNS_AND_SYMPTOMS = "SUBMIT_SIGNS_AND_SYMPTOMS";
    public static final String SUBMIT_MONITORING = "SUBMIT_MONITORING";
    public static final String CREATE_MONITORING_SESSION = "CREATE_MONITORING_SESSION";
    public static final String UPDATE_MONITORING_SESSION = "UPDATE_MONITORING_SESSION";
    public static final String GET_MONITORING_SESSIONS = "GET_MONITORING_SESSIONS";
    public static final String GET_DOCTORS = "GET_DOCTORS";
    public static final String CHOOSE_DOCTOR = "CHOOSE_DOCTOR";
    public static final String SET_PATIENT_INFO = "SET_PATIENT_INFO";
    public static final String GET_SIGNS_AND_SYMPTOMS = "GET_SIGNS_AND_SYMPTOMS";

    // Response statuses from the server
    public static final String OK = "OK";
    public static final String ERROR = "ERROR";
    public static final int SUCCESSFUL_SUBMISSION = -1;

    // Monitoring submission configuration
    private static final int TOTAL_FRAMES = 60000;
    private static final int FRAMES_PER_BLOCK = 1000;
    private static final int TOTAL_BLOCKS = TOTAL_FRAMES/FRAMES_PER_BLOCK;

    /*
    * NOTES:
    * A JSON response containing ERROR is not a communication exception, it is a response from the server that
    * PatientProtocol interprets.
    * We followed this logic: one serialization method per request action and one deserialization method per response action.
    * All serialization methods return String, representing the JSON message sent to the server.
    * All deserialization methods return the actual information needed: Patient, int, boolean, List<...>.
    * Server errors are handled consistently: methods returning objects or IDs throw an exception when the server returns "ERROR";
    * confirmation-only methods return "false" for "ERROR". The PatientController decides which messages to display in the GUI.
    * */

    /// Gson: provides methods for converting Java objects to JSON and JSON to Java objects
    /// JsonElement: the general representation of any JSON value. Allows our helper methods in this class to accept different
    ///types of request data. Thus applying polymorphism.
    /// JsonObject: a JSON object containing key-value pairs. It represents the patient's structured requests and server's responses

    // TODO THE SERVER MUST USE THE SAME ACTION NAMES AND FIELD NAMES -> WHICH IS OUR JSON "CONTRACT"

    /**
     * Constructor that initializes Gson with support for LocalDateTime.
     * Since Gson does not provide built-in serialization support for LocalDateTime.
     */
    public PatientProtocol() {
        GsonBuilder gsonBuilder = new GsonBuilder();
        this.gson = gsonBuilder.registerTypeAdapter(LocalDateTime.class, new TypeAdapter<LocalDateTime>() { // <-- Opening brace starts a hidden subclass!
            @Override
            public void write(JsonWriter out, LocalDateTime value) throws IOException {
                out.value(value.toString());
            }

            @Override
            public LocalDateTime read(JsonReader in) throws IOException {
                return LocalDateTime.parse(in.nextString());
            }
        }.nullSafe()).create();
    }

    /**
     * Serializes the user's account registration credentials.
     * @param user object of User that is registering.
     * @return the serialized login request ready to be sent to the server
     */
    public String toJsonUserRegistration(User user){
        // Guard clauses
        Objects.requireNonNull(user, "The user cannot be null");
        if(user.getUserID() != null){
            throw new IllegalArgumentException("The user already has an assigned ID");
        }

        // Serialize the monitoring session
        String serializedRequest = toJsonRequest(USER_REGISTRATION, gson.toJsonTree(user));
        return serializedRequest;
    }

    /**
     * Deserializes the User object returned by the server.
     * @param json JSON-format string containing the user's ID received from the server
     * @return the deserialized ID of the user
     */
    public int fromJsonUserRegistration(String json){
        JsonObject response = gson.fromJson(json, JsonObject.class);
        // Extract the data from the server's response
        JsonElement data = fromJsonResponseData(response, USER_REGISTRATION);

        // Guard clauses
        if(!data.isJsonObject()){
            throw new IllegalArgumentException("The response data must be a JSON object");
        }

        JsonObject dataObject = data.getAsJsonObject();
        if(!dataObject.has("userID") || dataObject.get("userID").isJsonNull()){
            throw new IllegalArgumentException("The response does not contain a user ID");
        }

        // Extract the user ID
        JsonElement idElement = dataObject.get("userID");
        int userID = idElement.getAsBigDecimal().intValueExact();
        return userID;
    }

    /**
     * Serializes the patient's account registration credentials.
     * @param patient object of Patient that is registering.
     * @return the serialized login request ready to be sent to the server.
     */
    public String toJsonClientRegistration(Patient patient){
        // Guard clauses
        Objects.requireNonNull(patient, "The patient cannot be null");
        if(patient.getPatientID() <=0){
            throw new IllegalArgumentException("The ID of the patient is invalid");
        }

        // Serialize the monitoring session
        String serializedRequest = toJsonRequest(CLIENT_REGISTRATION, gson.toJsonTree(patient));
        return serializedRequest;
    }

    /**
     * Deserializes the User object returned by the server.
     * @param json JSON-format string containing the client's ID received from the server
     * @return true if the request was successful or false otherwise.
     */
    public boolean fromJsonClientRegistration(String json){
        JsonObject response = gson.fromJson(json, JsonObject.class);

        boolean successfulResponse = fromJsonConfirmationResponse(response, CLIENT_REGISTRATION);
        return successfulResponse;
    }



    /**
     * Serializes the patient's login credentials.
     * @param username patient's username
     * @param password patient's password
     * @return the serialized login request ready to be sent to the server
     */
    public String toJsonLogin(String username, String password){
        // Guard clause
        if(username == null || username.isBlank() || password == null || password.isBlank()){
            throw new IllegalArgumentException("Username and password are required");
        }
        // TODO ADD if user.Role == Role.DOCTOR || user.Role == Role.ADMIN --> data = null so an error message is returned?

        JsonObject data = new JsonObject();
        data.addProperty("username", username);
        data.addProperty("password", password);

        String serializedRequest = toJsonRequest(LOGIN, data);
        return serializedRequest;
    }

    /**
     * Deserializes the patient object returned by the server.
     * @param json JSON-format string containing the patient received from the server
     * @return the deserialized patient object
     */
    public Patient fromJsonLogin(String json){
        JsonObject response = gson.fromJson(json, JsonObject.class);

        // Extract the data from the server response
        JsonElement data = fromJsonResponseData(response, LOGIN);

        Patient deserializedPatient = gson.fromJson(data, Patient.class);
        return deserializedPatient;
    }

    /**
     * Serializes the patient's signs and symptoms questionnaire
     * @param signsAndSymptomsQuestionnaire object to serialize
     * @return serialized JSON request
     */
    public String toJsonSignsAndSymptoms(SignsAndSymptoms signsAndSymptomsQuestionnaire){
        // Guard clause
        Objects.requireNonNull(signsAndSymptomsQuestionnaire, "The questionnaire cannot be null");

        String serializedRequest = toJsonRequest(SUBMIT_SIGNS_AND_SYMPTOMS, gson.toJsonTree(signsAndSymptomsQuestionnaire));
        return serializedRequest;
    }

    // TODO STILL NEED TO FIND OUT IF THE DESERIALIZATION SHOULD RETURN THE SIGNS AND SYMPTOMS OBJECT OR ONLY ITS ID --> return only the id!

    /**
     * Deserializes the ID generated by the database after successfully storing the patient's signs and symptoms.
     * @param json JSON-format string containing the server's response
     * @return the signs and symptoms ID assigned by the database
     */
    public int fromJsonSignsAndSymptoms(String json){
        JsonObject response = gson.fromJson(json, JsonObject.class);

        // Extract the data from the server response
        JsonElement data = fromJsonResponseData(response, SUBMIT_SIGNS_AND_SYMPTOMS);

        // Guard clause to verify the expected data structure
        if(!data.isJsonObject()){
            throw new IllegalArgumentException("The response data must be a JSON object");
        }

        JsonObject dataObject = data.getAsJsonObject();

        // Guard clause to verify that the signs and symptoms ID exists
        if(!dataObject.has("signsAndSymptomsID") || dataObject.get("signsAndSymptomsID").isJsonNull()){
            throw new IllegalArgumentException("The response does not contain a signs and symptoms ID");

        }

        // Extract the ID
        JsonElement idElement = dataObject.get("signsAndSymptomsID");
        int signsAndSymptomsID = idElement.getAsBigDecimal().intValueExact();

        // Guard clause
        if(signsAndSymptomsID <= 0){ // Technically, this could never happen since the ID is automatically assigned by the database
            //However, we include this sanity check as it is a good practice if we decide to change our DB provider in the future
            throw new IllegalArgumentException("The signs and symptoms ID must be positive");
        }
        return signsAndSymptomsID;
    }

    /**
     * Serializes the recorded physiological signal frames into multiple JSON requests belonging to the same monitoring session.
     * @param monitoringSessionID ID assigned by the database
     * @param samplingFrequency acquisition frequency in Hz
     * @param channelsToAcquire acquired physiological channels
     * @param recordedFrames complete list of recorded frames
     * @return the list of serialized monitoring requests
     */
    public List<String> toJsonMonitoring(int monitoringSessionID, int samplingFrequency, int[] channelsToAcquire,
                                         List<Frame> recordedFrames){
        // Guard clauses
        Objects.requireNonNull(channelsToAcquire, "The channels cannot be null");
        Objects.requireNonNull(recordedFrames, "The recorded frames cannot be null");
        if(monitoringSessionID <= 0){ // Technically, this could never happen since the ID is automatically assigned by the database
            //However, we include this sanity check as it is a good practice if we decide to change our DB provider in the future
            throw new IllegalArgumentException("The monitoring session ID must be positive");
        }
        if(samplingFrequency != 100){
            throw new IllegalArgumentException("The sampling frequency must be 100 Hz");
        }
        if(channelsToAcquire.length == 0 || channelsToAcquire.length > 2){
            throw new IllegalArgumentException("One or two channels must be selected");
        }

        for(int channel : channelsToAcquire){
            if(channel != 0 && channel != 1){
                throw new IllegalArgumentException("Only EMG and ECG channels are supported");
            }
        }
        if(channelsToAcquire.length == 2 && channelsToAcquire[0] >= channelsToAcquire[1]){
            throw new IllegalArgumentException("Channels must be in ascending order");
        }

        // Create a list containing all the serialized JSON requests
        List<String> serializedRequests = new ArrayList<>();
        for(int blockIndex=0; blockIndex<TOTAL_BLOCKS; blockIndex++){ // from 0 to 59
            // Calculate the frame indices for the current block
            int startIndex = blockIndex * FRAMES_PER_BLOCK; // e.g., Block 0: startIndex = 0 * 1000 = 0
            int endIndex = startIndex + FRAMES_PER_BLOCK - 1; // e.g., Block 0 = endIndex = 0 + 1000 - 1 = 999

            // Create the data object
            JsonObject data = new JsonObject();
            data.addProperty("monitoringSessionID", monitoringSessionID);
            data.addProperty("samplingFrequency", samplingFrequency);
            data.add("channelsToAcquire", gson.toJsonTree(channelsToAcquire));
            data.addProperty("blockIndex", blockIndex);
            data.addProperty("totalBlocks", TOTAL_BLOCKS);
            JsonArray oneBlockFramesArray = new JsonArray(); // JSON array containing the frames of this block

            for(int frameIndex=startIndex; frameIndex<=endIndex; frameIndex++){
                Frame frame = recordedFrames.get(frameIndex);
                JsonArray oneFrameArray = new JsonArray(); // JSON array containing the samples of one frame

                for(int channelIndex=0; channelIndex<channelsToAcquire.length; channelIndex++){
                    oneFrameArray.add(frame.analog[channelIndex]); // extract the samples of the selected channel/(s)
                    // NOTE: BITalino.decode() stores the acquired samples consecutively, starting at analog[0],
                    //regardless of the physical channels selected
                }

                oneBlockFramesArray.add(oneFrameArray); // add the frame to the current block
            }

            data.add("frames", oneBlockFramesArray); // add the frames to the current block

            // Serialize one request per block
            String serializedRequest = toJsonRequest(SUBMIT_MONITORING, data);
            serializedRequests.add(serializedRequest); // add the serialized request to the list
        }
        return serializedRequests;
    }

    /**
     * Deserializes the server response after submitting ONE block of physiological monitoring data
     * @param json JSON-format string containing the server's response
     * @return -1 if the block was successfully submitted. Otherwise, the index of the failed block
     */
    public int fromJsonMonitoring(String json){
        JsonObject response = gson.fromJson(json, JsonObject.class);

        // TODO FIX THIS: call the fromJsonConfirmationResponse directly??
        // Extract the common structure of the server's response
        JsonObject response = fromJsonConfirmationResponse(response, SUBMIT_MONITORING);

        String status = response.get("status").getAsString();

        // CASE 1: successful submission
        if(OK.equals(status)){
            return SUCCESSFUL_SUBMISSION;
        }

        // CASE 2: unsuccessful submission
        // Guard clauses
        if(!response.has("data") || !response.get("data").isJsonObject()){
            throw new IllegalArgumentException("The response must contain a JSON data object");
        }
        JsonObject dataObject = response.getAsJsonObject("data");

        if(!dataObject.has("blockIndex") || dataObject.get("blockIndex").isJsonNull()){
            throw new IllegalArgumentException("The response does not contain a block index");
        }

        int blockIndex = dataObject.get("blockIndex").getAsBigDecimal().intValueExact();

        if(blockIndex < 0 || blockIndex >= TOTAL_BLOCKS){ // We verify that the block index is within the expected range
            //(which should be because this class has serialized it), but we check it anyway, just in case the server
            //accidentally returns an invalid index
            throw new IllegalArgumentException("Invalid monitoring block index");
        }

        return blockIndex;
    }

    /**
     * Serializes a new monitoring session that has not yet been inserted into the database.
     * @param monitoringSession monitoring session to be created
     * @return the serialized monitoring session request
     */
    public String toJsonMonitoringSession(MonitoringSession monitoringSession){
        // Guard clauses
        Objects.requireNonNull(monitoringSession, "The monitoring session cannot be null");
        if(monitoringSession.getMonitoringSessionID() != null){
            throw new IllegalArgumentException("The monitoring session already has an assigned ID");
        }
        if(monitoringSession.getPatientID() <= 0){ // Technically, this could never happen since the ID is automatically assigned by the database
            //However, we include this sanity check as it is a good practice if we decide to change our DB provider in the future
            throw new IllegalArgumentException("The patient ID must be positive");
        }
        if(monitoringSession.getSignsAndSymptomsID() == null || monitoringSession.getSignsAndSymptomsID() <= 0){ // Technically, this could never happen since the ID is automatically assigned by the database
            //However, we include this sanity check as it is a good practice if we decide to change our DB provider in the future
            throw new IllegalArgumentException("The monitoring session must have an associated signs and symptoms questionnaire ID");
        }

        // Serialize the monitoring session
        String serializedRequest = toJsonRequest(CREATE_MONITORING_SESSION, gson.toJsonTree(monitoringSession));
        return serializedRequest;
    }

    /**
     * Deserializes the server response after creating a new monitoring session.
     * @param json JSON-format string containing the server's response
     * @return the monitoring session ID generated by the database
     */
    public int fromJsonMonitoringSession(String json){
        JsonObject response = gson.fromJson(json, JsonObject.class);

        // Extract the data from the server's response
        JsonElement data = fromJsonResponseData(response, CREATE_MONITORING_SESSION);

        // Guard clauses
        if(!data.isJsonObject()){
            throw new IllegalArgumentException("The response data must be a JSON object");
        }

        JsonObject dataObject = data.getAsJsonObject();
        if(!dataObject.has("monitoringSessionID") || dataObject.get("monitoringSessionID").isJsonNull()){
            throw new IllegalArgumentException("The response does not contain a monitoring session ID");
        }

        // Extract the monitoring session ID
        JsonElement idElement = dataObject.get("monitoringSessionID");
        int monitoringSessionID = idElement.getAsBigDecimal().intValueExact();
        return monitoringSessionID;
    }

    /**
     * Serializes a request to update the acquisition information of an existing monitoring session.
     * @param monitoringSession monitoring session to be updated
     * @return the serialized update request
     */
    public String toJsonUpdateMonitoringSession(MonitoringSession monitoringSession){
        // Guard clauses
        Objects.requireNonNull(monitoringSession, "The monitoring session cannot be null");
        if(monitoringSession.getMonitoringSessionID() == null || monitoringSession.getMonitoringSessionID() <= 0){ // Technically, this could never happen since the ID is automatically assigned by the database
            //However, we include this sanity check as it is a good practice if we decide to change our DB provider in the future
            throw new IllegalArgumentException("The monitoring session must have a valid assigned ID");
        }
        Objects.requireNonNull(monitoringSession.getMonitoringState(), "The monitoring state cannot be null");
        Objects.requireNonNull(monitoringSession.getSignalMeasured(), "The signal measured cannot be null");

        // NOTE: the server is responsible for completing the session. A monitoring session is completed when it has been
        //successfully sent to the server
        if(monitoringSession.getMonitoringState() == MonitoringState.COMPLETED_MONITORING){
            throw new IllegalArgumentException("Only the server can mark as completed a monitoring session");
        }

        // Create the data object
        // NOTE: we don't serialize the entire MonitoringSession object using gson.toJsonTree(monitoringSession).
        //Instead, we manually create the JSON data object containing only the session ID and the attributes that can be updated.
        //This prevents the update operation from unnecessarily transmitting extra information that is already stored in the database
        JsonObject data = new JsonObject();
        data.addProperty("monitoringSessionID", monitoringSession.getMonitoringSessionID());
        data.add("startTime", gson.toJsonTree(monitoringSession.getStartTime()));
        data.add("endTime", gson.toJsonTree(monitoringSession.getEndTime()));
        data.add("monitoringState", gson.toJsonTree(monitoringSession.getMonitoringState()));
        data.add("signalMeasured", gson.toJsonTree(monitoringSession.getSignalMeasured()));

        // Serialize the request
        String serializedRequest = toJsonRequest(UPDATE_MONITORING_SESSION, data);
        return serializedRequest;
    }

    /**
     * Deserializes the server's response after updating an existing monitoring session.
     * @param json JSON-format string containing the server's response
     * @return true if the session was successfully updated. Otherwise, false
     */
    public boolean fromJsonUpdateMonitoringSession(String json){
        JsonObject response = gson.fromJson(json, JsonObject.class);


        boolean successfulResponse = fromJsonConfirmationResponse(response, UPDATE_MONITORING_SESSION);
        return successfulResponse;
    }

    /**
     * Serializes a request to retrieve all monitoring sessions.
     * @param patientID ID of the patient whose monitoring sessions are to be retrieved
     * @return the serialized request
     */
    public String toJsonGetMonitoringSessions(int patientID){
        // Guard clause
        if(patientID <= 0){ // Technically, this could never happen since the ID is automatically assigned by the database
            //However, we include this sanity check as it is a good practice if we decide to change our DB provider in the future
            throw new IllegalArgumentException("The patient ID must be positive");
        }

        // Create the data object
        JsonObject data = new JsonObject();
        data.addProperty("patientID", patientID);

        // Serialize the request
        String serializedRequest = toJsonRequest(GET_MONITORING_SESSIONS, data);
        return serializedRequest;
    }

    /**
     * Deserializes the server's response containing the monitoring sessions associated with a particular patient.
     * @param json JSON-format string containing the server's response
     * @return the list of the patient's monitoring sessions
     */
    public List<MonitoringSession> fromJsonGetMonitoringSessions(String json){
        JsonObject response = gson.fromJson(json, JsonObject.class);

        // Extract the data from the server's response
        JsonElement data = fromJsonResponseData(response, GET_MONITORING_SESSIONS);

        // Guard clause
        if(!data.isJsonArray()){
            throw new IllegalArgumentException("The response data must be a JSON array");
        }

        JsonArray serializedMonitoringSessionsArray = data.getAsJsonArray();

        // Create a list containing the deserialized monitoring sessions
        List<MonitoringSession> deserializedMonitoringSessionsList = new ArrayList<>();
        for(JsonElement element : serializedMonitoringSessionsArray){ // we iterate over the JSON array and deserialize
            //each monitoring session individually
            MonitoringSession deserializedMonitoringSession = gson.fromJson(element, MonitoringSession.class);
            deserializedMonitoringSessionsList.add(deserializedMonitoringSession); // add each deserialized monitoring session to the list
        }

        return deserializedMonitoringSessionsList;
    }

    /**
     * Serializes a request to retrieve the doctors whose accounts have been approved by the administrator.
     * The server is responsible for filtering the doctors according to their account status.
     * @return the serialized request
     */
    public String toJsonGetDoctors(){
        // Create an empty data object
        JsonObject data = new JsonObject();

        // Serialize the request
        String serializedRequest = toJsonRequest(GET_DOCTORS, data);
        return serializedRequest;
    }

    /**
     * Deserializes the server's response containing the list of doctors whose accounts have been approved by the administrator.
     * @param json JSON-format string containing the server's response
     * @return the list of approved doctors
     */
    public List<Doctor> fromJsonGetDoctors(String json){
        JsonObject response = gson.fromJson(json, JsonObject.class);

        // Extract the data from the server's response
        JsonElement data = fromJsonResponseData(response, GET_DOCTORS);

        // Guard clause
        if(!data.isJsonArray()){
            throw new IllegalArgumentException("The response data must be a JSON array");
        }

        JsonArray serializedDoctorsArray = data.getAsJsonArray();

        // Create a list containing the deserialized doctors
        List<Doctor> deserializedDoctorsList = new ArrayList<>();
        for(JsonElement element : serializedDoctorsArray){ // we iterate over the JSON array and deserialize
            //each doctor individually
            if(!element.isJsonObject()){
                throw new IllegalArgumentException("Each doctor must be a JSON object");
            }
            Doctor deserializedDoctor = gson.fromJson(element, Doctor.class);

            if(deserializedDoctor.getStatus() != AccountStatus.APPROVED){ // If the server accidentally returns an unapproved doctor,
                //we detect that the server has not fulfilled the agreed JSON contract
                throw new IllegalArgumentException("The response contains a doctor without an approved account");
            }
            deserializedDoctorsList.add(deserializedDoctor);
        }

        return deserializedDoctorsList;
    }

    /**
     * Serializes a request to assign the selected doctor to a particular patient.
     * @param patientID ID of the patient choosing the doctor
     * @param doctorID ID of the selected doctor
     * @return the serialized request
     */
    public String toJsonChooseDoctor(int patientID, int doctorID){
        // Guard clauses
        if(patientID <= 0){ // Technically, this could never happen since the ID is automatically assigned by the database
            //However, we include this sanity check as it is a good practice if we decide to change our DB provider in the future
            throw new IllegalArgumentException("The patient ID must be positive");
        }
        if(doctorID <= 0){ // Technically, this could never happen since the ID is automatically assigned by the database
            //However, we include this sanity check as it is a good practice if we decide to change our DB provider in the future
            throw new IllegalArgumentException("The doctor ID must be positive");
        }

        // Create the data object
        JsonObject data = new JsonObject();
        data.addProperty("patientID", patientID);
        data.addProperty("doctorID", doctorID);

        // Serialize the request
        String serializedRequest = toJsonRequest(CHOOSE_DOCTOR, data);

        return serializedRequest;
    }

    /**
     * Deserializes the server's response after assigning the selected doctor to the patient.
     * @param json JSON-format string containing the server's response
     * @return true if the doctor was successfully assigned. Otherwise, false
     */
    public boolean fromJsonChooseDoctor(String json){
        JsonObject response = gson.fromJson(json, JsonObject.class);

        boolean successfulResponse = fromJsonConfirmationResponse(response, CHOOSE_DOCTOR);
        return successfulResponse;
    }

    /**
     * Serializes a request to update an existing patient's information in the database.
     * @param patient Patient object containing updated information
     * @return the serialized request ready to be sent to the server
     */
    public String toJsonSetPatientInfo(Patient patient){
        // Guard clauses
        Objects.requireNonNull(patient, "The patient cannot be null");
        if(patient.getPatientID() <= 0){ // Adjust getter if your ID field is named differently or primitive int
            throw new IllegalArgumentException("The patient must have a valid positive ID");
        }
        if(patient.getName() == null || patient.getName().isBlank()){
            throw new IllegalArgumentException("The patient's name is required");
        }
        if(patient.getSurname() == null || patient.getSurname().isBlank()){
            throw new IllegalArgumentException("The patient's surname is required");
        }
        if(patient.getEmail() == null || patient.getEmail().isBlank()){
            throw new IllegalArgumentException("The patient's email is required");
        }
        if(patient.getDateOfBirth() == null){
            throw new IllegalArgumentException("The patient's date of birth is required");
        }

        // Serialize the request
        String serializedRequest = toJsonRequest(SET_PATIENT_INFO, gson.toJsonTree(patient));
        return serializedRequest;
    }

    /**
     * Deserializes the server's response after updating a patient's information.
     * @param json JSON-format string containing the server's response
     * @return true if the patient's information was successfully updated. Otherwise, false
     */
    public boolean fromJsonSetPatientInfo(String json){
        JsonObject response = gson.fromJson(json, JsonObject.class);

        boolean successfulResponse = fromJsonConfirmationResponse(response, SET_PATIENT_INFO);
        return successfulResponse;
    }

    // TODO FIND OUT WHERE DO WE STORE THE RECORDING IN FLIES? SHOULD THERE BE A REFERENCE TO THEM IN THE DB?



    // Private helper methods

    /**
     * Builds the common JSON request structure with a type, action and data fields.
     * @param action requested action to the server
     * @param data data to be transmitted to the server
     * @return the common JSON request structure
     */
    private String toJsonRequest(String action, JsonElement data){
        JsonObject request = new JsonObject();
        request.addProperty("type", REQUEST);
        request.addProperty("action", action);
        request.add("data", data);

        // Serialize the request to JSON
        return gson.toJson(request);
    }

    /**
     * Validates the server's response according to the common structure, including the type, action, status, data and info fields.
     * @param response parsed string containing the server's response
     * @param expectedAction action associated with the server's response
     * @return true if the response is valid or throws the appropriate exception otherwise
     * @throws IllegalArgumentException if the required fields are missing or contain unexpected values
     */
    private boolean isFromJsonResponseValid(JsonObject response, String expectedAction){
        // Guard clauses
        Objects.requireNonNull(response, "The server response cannot be null");

        // Check required fields exist and are not null
        if (!response.has("type") || response.get("type").isJsonNull()
                || !response.has("action") || response.get("action").isJsonNull()
                || !response.has("status") || response.get("status").isJsonNull()) {
            throw new IllegalArgumentException("Malformed server response: missing required fields");
        }

        // Reject any extra/unexpected fields
        for (String key : response.keySet()) {
            if (!"type".equals(key) && !"action".equals(key) && !"status".equals(key) && !"data".equals(key) && !"info".equals(key)) {
                throw new IllegalArgumentException("Malformed server response: unexpected field '" + key + "'");
            }
        }

        // Validate field values
        String type = response.get("type").getAsString();
        String action = response.get("action").getAsString();
        String status = response.get("status").getAsString();

        if (!RESPONSE.equals(type)) {
            throw new IllegalArgumentException("Invalid response type: " + type);
        }
        if (!expectedAction.equals(action)) {
            throw new IllegalArgumentException("Unexpected response action: " + action);
        }
        if (!OK.equals(status) && !ERROR.equals(status)) {
            // NOTE: A server "ERROR" status indicates an error during action execution, not a malformed envelope
            throw new IllegalArgumentException("Unknown response status: " + status);
        }

        return true;
    }

    /**
     * Deserializes the successful server's response with its associated data.
     * @param response parsed string containing the server's response
     * @param expectedAction string containing the action linked to the server response
     * @return the deserialize response or throws an exception if the server reports an error
     */
    private JsonElement fromJsonResponseData(JsonObject response, String expectedAction){
        boolean isValid = isFromJsonResponseValid(response, expectedAction);
        if(isValid) {
            String status = response.get("status").getAsString();
            // Guard clauses
            if (ERROR.equals(status)) {
                String info;
                if (response.has("info") && !response.get("info").isJsonNull()) {
                    info = response.get("info").getAsString();
                } else {
                    info = "Unknown server error"; // we establish a default message
                }
                throw new IllegalStateException(info);
            }
            if (!response.has("data") || response.get("data").isJsonNull()) {
                throw new IllegalArgumentException("The response does not contain data");
            }
            return response.get("data");
        } else{
            throw new IllegalArgumentException("Malformed server response");
        }
    }

    /**
     * Deserializes a confirmation-only response from the server.
     * @param response parsed string containing the server's response
     * @param expectedAction string containing the action linked to the server response
     * @return true for a confirmation response, false if there was an error
     */
    private boolean fromJsonConfirmationResponse(JsonObject response, String expectedAction){
        boolean isValid = isFromJsonResponseValid(response, expectedAction);

        if(isValid) {
            if (OK.equals(response.get("status").getAsString())) {
                return true;
            } else {
                return false;
            }
        }else{
            throw new IllegalArgumentException("Malformed server response");
        }
    }
}