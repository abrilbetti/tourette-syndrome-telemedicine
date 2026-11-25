package patient.infrastructure.protocol;

import com.google.gson.*;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;
import org.tourette.common.model.Patient;
import org.tourette.common.model.SignsAndSymptoms;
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
    public static final String LOGIN = "LOGIN";
    public static final String SUBMIT_SIGNS_AND_SYMPTOMS = "SUBMIT_SIGNS_AND_SYMPTOMS";
    public static final String SUBMIT_MONITORING = "SUBMIT_MONITORING";
    public static final String GET_MONITORING_SESSIONS = "GET_MONITORING_SESSIONS";
    public static final String FIND_DOCTORS = "FIND_DOCTORS";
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
     * Serializes the patient's login credentials.
     * @param username patient's username
     * @param password patient's password
     * @return the serialized login request ready to be sent to the server
     */
    public String serializeLogin(String username, String password){
        // Guard clause
        if(username == null || username.isBlank() || password == null || password.isBlank()){
            throw new IllegalArgumentException("Username and password are required");
        }

        JsonObject data = new JsonObject();
        data.addProperty("username", username);
        data.addProperty("password", password);

        String serializedRequest = serializeRequest(LOGIN, data);
        return serializedRequest;
    }

    /**
     * Deserializes the patient object returned by the server.
     * @param json JSON-format string containing the patient received from the server
     * @return the deserialized patient object
     */
    public Patient deserializeLogin(String json){
        // Extract the data from the server response
        JsonElement data = deserializeResponseData(json, LOGIN);

        Patient deserializedPatient = gson.fromJson(data, Patient.class);
        return deserializedPatient;
    }

    /**
     * Serializes the patient's signs and symptoms questionnaire
     * @param signsAndSymptomsQuestionnaire object to serialize
     * @return serialized JSON request
     */
    public String serializeSignsAndSymptoms(SignsAndSymptoms signsAndSymptomsQuestionnaire){
        // Guard clause
        Objects.requireNonNull(signsAndSymptomsQuestionnaire, "The questionnaire cannot be null");

        String serializedRequest = serializeRequest(SUBMIT_SIGNS_AND_SYMPTOMS, gson.toJsonTree(signsAndSymptomsQuestionnaire));
        return serializedRequest;
    }

    // TODO STILL NEED TO FIND OUT IF THE DESERIALIZATION SHOULD RETURN THE SIGNS AND SYMPTOMS OBJECT OR ONLY ITS ID --> return only the id!

    /**
     * Deserializes the ID generated by the database after successfully storing the patient's signs and symptoms.
     * @param json JSON-format string containing the server's response
     * @return the signs and symptoms ID assigned by the database
     */
    public int deserializeSignsAndSymptoms(String json){
        // Extract the data from the server response
        JsonElement data = deserializeResponseData(json, SUBMIT_SIGNS_AND_SYMPTOMS);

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
        if(signsAndSymptomsID <= 0){ // Technically, this could never happen as the ID is assigned by the database automatically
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
    public List<String> serializeMonitoring(int monitoringSessionID, int samplingFrequency, int[] channelsToAcquire,
                                            List<Frame> recordedFrames){
        // Guard clauses
        Objects.requireNonNull(channelsToAcquire, "The channels cannot be null");
        Objects.requireNonNull(recordedFrames, "The recorded frames cannot be null");
        if(monitoringSessionID <= 0){ // Technically, this could never happen as the ID is assigned by the database automatically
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
            String serializedRequest = serializeRequest(SUBMIT_MONITORING, data);
            serializedRequests.add(serializedRequest); // add the serialized request to the list
        }
        return serializedRequests;
    }

    /**
     * Deserializes the server response after submitting ONE block of physiological monitoring data
     * @param json JSON-format string containing the server's response
     * @return -1 if the block was successfully submitted. Otherwise, the index of the failed block
     */
    public int deserializeMonitoring(String json){
        // Extract the common structure of the server's response
        JsonObject response = deserializeResponseTypeActionStatus(json, SUBMIT_MONITORING);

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
            //made a mistake when sending it
            throw new IllegalArgumentException("Invalid monitoring block index");
        }

        return blockIndex;
    }


    // Private helper methods

    /**
     * Builds the common JSON request structure.
     * @param action requested action to the server
     * @param data data to be transmitted to the server
     * @return the common JSON request structure
     */
    private String serializeRequest(String action, JsonElement data){
        JsonObject request = new JsonObject();
        request.addProperty("type", REQUEST);
        request.addProperty("action", action);
        request.add("data", data);

        // Serialize the request to JSON
        return gson.toJson(request);
    }

    /**
     * Deserializes the successful server's response without its data (in case the message contains data).
     * @param json string containing the type, action and status from the server's response
     * @param expectedAction string containing the action linked to the server response
     * @return the deserialized JsonObject response if valid. Otherwise, throws an exception for malformed responses
     */
    private JsonObject deserializeResponseTypeActionStatus(String json, String expectedAction){
        // Guard clauses
        Objects.requireNonNull(json, "The server response cannot be null");

        JsonObject response = JsonParser.parseString(json).getAsJsonObject();

        if(!response.has("type") || !response.has("action") || !response.has("status")){
            throw new IllegalArgumentException("Malformed server response: missing required fields");
        }

        String type = response.get("type").getAsString();
        String action = response.get("action").getAsString();
        String status = response.get("status").getAsString();

        if(!RESPONSE.equals(type)){
            throw new IllegalArgumentException("Invalid response type: " + type);
        }
        if(!expectedAction.equals(action)){
            throw new IllegalArgumentException("Unexpected response action: " + action);
        }
        if(!OK.equals(status) && !ERROR.equals(status)){
            // NOTE: A server "ERROR" status indicates an error during its action execution, not a communication error
            throw new IllegalArgumentException("Unknown response status: " + status);
        }

        return response;
    }

    /**
     * Deserializes the successful server's response with its associated data.
     * @param json string containing the type, action, status and data from the server's response
     * @param expectedAction string containing the action linked to the server response
     * @return the deserialize response or throws an exception if the server reports an error
     */
    private JsonElement deserializeResponseData(String json, String expectedAction){
        JsonObject response = deserializeResponseTypeActionStatus(json, expectedAction);
        String status = response.get("status").getAsString();

        // Guard clauses
        if(ERROR.equals(status)){
            String info;
            if(response.has("info") && !response.get("info").isJsonNull()){
                info = response.get("info").getAsString();
            } else{
                info = "Unknown server error"; // we establish a default message
            }
            throw new IllegalStateException(info);
        }
        if(!response.has("data") || response.get("data").isJsonNull()){
            throw new IllegalArgumentException("The response does not contain data");
        }

        return response.get("data");
    }

    /**
     * Deserializes a confirmation-only response from the server.
     * @param json string containing the type, action and status from the server's response
     * @param expectedAction string containing the action linked to the server response
     * @return true for a confirmation response, false if there was an error
     */
    private boolean deserializeConfirmationResponse(String json, String expectedAction){
        JsonObject response = deserializeResponseTypeActionStatus(json, expectedAction);

        if(OK.equals(response.get("status").getAsString())){
            return true;
        } else {
            return false;
        }
    }
}
