package patient.infrastructure.protocol;

import com.google.gson.*;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;
import org.tourette.common.model.Patient;
import org.tourette.common.model.SignsAndSymptoms;

import java.io.IOException;
import java.time.LocalDateTime;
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

    // Monitoring submission configuration
    private static final int TOTAL_FRAMES = 60000;
    private static final int FRAMES_PER_BLOCK = 1000;
    private static final int TOTAL_BLOCKS = TOTAL_FRAMES/FRAMES_PER_BLOCK;
    private static final int NUMBER_OF_CHANNELS = 2; // TODO CHECK THIS WHEN IMPLEMENTING SERIALIZEMONITORING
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

    // TODO STILL NEED TO FIND OUT IF THE DESERIALIZATION SHOULD RETURN THE SIGNS AND SYMPTOMS OBJECT OR ONLY ITS ID

//    public List<String> createMonitoringRequests(int[]  recordedFrames){
//        // TODO DETERMINE WHICH IS THE MONITORINGSESSIONID --> done!
//    }

//    public List<String> createMonitoringRequests(...)
//
//    public boolean isSuccessfulResponse(String responseFromServer)

    // Private helper methods

    /**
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
     * Deserializes the successful server's response.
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
     * Deserializes the successful server's response.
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
