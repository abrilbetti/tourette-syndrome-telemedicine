package patient.infrastructure.protocol;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import org.tourette.common.model.SignsAndSymptoms;

import java.util.List;

/**
 * Defines the patient-side application communication protocol.
 * This class is responsible for serializing outgoing messages into JSON and for deserializing incoming JSON responses
 * from the server.
 */
public class PatientProtocol {
    private final Gson gson = new Gson();
    // Message types
    public static final String REQUEST = "REQUEST";
    public static final String RESPONSE = "RESPONSE";

    // Request actions
    public static final String SUBMIT_SIGNS_AND_SYMPTOMS = "SUBMIT_SIGNS_AND_SYMPTOMS";
    public static final String SUBMIT_MONITORING = "SUBMIT_MONITORING";

    // Response statuses from the server
    public static final String OK = "OK";
    public static final String ERROR = "ERROR";

    // Configuration for the monitoring submission
    private static final int TOTAL_FRAMES = 60000;
    private static final int FRAMES_PER_BLOCK = 1000;
    private static final int TOTAL_BLOCKS = TOTAL_FRAMES/FRAMES_PER_BLOCK;
    private static final int NUMBER_OF_CHANNELS = 2;
    /*
    * NOTE: a JSON response containing ERROR is not a communication exception, it is a response from the server that
    * PatientProtocol interprets
    * */

    /**
     * Serializes the patient's signs and symptoms questionnaire
     * @param signsAndSymptomsQuestionnaire object representing the patient's signs and symptoms
     * @return serialized JSON request
     */
    public String createSignsAndSymptomsRequest(SignsAndSymptoms signsAndSymptomsQuestionnaire){
        // Guard clauses
        if(signsAndSymptomsQuestionnaire == null){
            throw new IllegalArgumentException("The questionnaire cannot be null");
        }
        JsonObject request = new JsonObject();
        request.addProperty("type", REQUEST);
        request.addProperty("action", SUBMIT_SIGNS_AND_SYMPTOMS);
        request.add("data", gson.toJsonTree(signsAndSymptomsQuestionnaire));

        // Serialize the request to JSON
        return gson.toJson(request);
    }

//    public List<String> createMonitoringRequests(int[]  recordedFrames){
//        // TODO DETERMINE WHICH IS THE MONITORINGSESSIONID
//    }

//    public List<String> createMonitoringRequests(...)
//
//    public boolean isSuccessfulResponse(String responseFromServer)

    /* Message types implemented by this class:
    * Message 1: signs and symptoms questionnaire
    * {
        "type": "REQUEST",
        "action": "SUBMIT_QUESTIONNAIRE",
        "data": {
            "patientId": "P001",
            "motorTics": true,
            "vocalTics": false
        }
    }
    * Message 2: physiological recording block. NOTE: each actual block will contain 1,000 frames, with each frame
    * containing an EMG sample and/or an ECG sample
    * {
      "type": "REQUEST",
      "action": "SUBMIT_MONITORING",
      "sessionId": "S001",
      "seq": 0,
      "totalBlocks": 60,
      "data": [
        [512, 487],
        [514, 489]
      ]
    }
    * Message 3: server response
    * {
      "type": "RESPONSE",
      "status": "OK",
      "info": "Recording stored successfully"
    }
    * {
      "type": "RESPONSE",
      "status": "ERROR",
      "info": "Invalid recording data"
    }
    * */
}
