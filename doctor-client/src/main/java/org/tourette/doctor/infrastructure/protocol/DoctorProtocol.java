package org.tourette.doctor.infrastructure.protocol;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;
import org.tourette.doctor.exceptions.DoctorProtocolException;
import org.tourette.doctor.exceptions.RequestRejectedException;
import org.tourette.doctor.model.Doctor;
import org.tourette.doctor.model.MonitoringSession;
import org.tourette.doctor.model.Patient;
import org.tourette.doctor.model.SignalRecording;
import org.tourette.doctor.model.SignsAndSymptoms;
import org.tourette.doctor.model.enums.DoctorSpecialty;
import org.tourette.doctor.model.enums.Gender;
import org.tourette.doctor.model.enums.SignalMeasured;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Text-based protocol of the doctor application: it converts the requests of the doctor into JSON lines and the JSON
 * answers of the server into Java objects. It is the doctor-side partner of the server's ServerProtocol: the action
 * names and the field names are exactly the same.
 * <ul>
 *     <li>Request: {"type":"REQUEST","action":"DOCTOR_LOGIN","data":{...}}</li>
 *     <li>Answer: {"type":"RESPONSE","action":"DOCTOR_LOGIN","status":"OK"|"ERROR","data":...,"info":"..."}</li>
 * </ul>
 * Every answer is checked before it is used (we never trust data that comes from the network): it must be a JSON
 * object with only the five fields above, its action must be the action of the request, and the data must have the
 * expected fields with valid values. Then:
 * <ul>
 *     <li>status ERROR: {@link RequestRejectedException} with the "info" text of the server.</li>
 *     <li>anything wrong in the answer: {@link DoctorProtocolException}.</li>
 * </ul>
 * This class only converts text. It never uses the network (that is the job of DoctorServerConnection) and it has
 * no state that changes.
 */
public class DoctorProtocol {

    //Message types and status
    public static final String REQUEST = "REQUEST";
    public static final String RESPONSE = "RESPONSE";
    public static final String OK = "OK";
    public static final String ERROR = "ERROR";

    // Actions of the doctor application (the same names as in ServerProtocol)
    public static final String DOCTOR_REGISTRATION = "DOCTOR_REGISTRATION";
    public static final String DOCTOR_LOGIN = "DOCTOR_LOGIN";
    public static final String GET_ASSIGNED_PATIENTS = "GET_ASSIGNED_PATIENTS";
    public static final String GET_PATIENT_SIGNS_AND_SYMPTOMS = "GET_PATIENT_SIGNS_AND_SYMPTOMS";
    public static final String GET_PATIENT_MONITORING_SESSIONS = "GET_PATIENT_MONITORING_SESSIONS";
    public static final String GET_MONITORING_SIGNAL = "GET_MONITORING_SIGNAL";
    public static final String SUBMIT_FEEDBACK = "SUBMIT_FEEDBACK";

    /** Longest comment accepted by the server (ServerProtocol.MAX_FEEDBACK_LENGTH) */
    public static final int MAX_FEEDBACK_LENGTH = 2000;

    private static final Set<String> RESPONSE_FIELDS = Set.of("type", "action", "status", "data", "info");
    private static final int MAX_SAMPLE_VALUE = 1023; // BITalino analog channels have 10 bits

    private final Gson gson;

    /**
     * Creates the Gson object with type adapters for the dates, which travel as text:
     * LocalDate as "2004-03-15" and LocalDateTime as "2026-11-29T10:15:30" (the same format as the server).
     */
    public DoctorProtocol() {
        GsonBuilder gsonBuilder = new GsonBuilder();
        gsonBuilder.registerTypeAdapter(LocalDateTime.class, new TypeAdapter<LocalDateTime>() {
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
        this.gson = gsonBuilder.create(); // no pretty printing: every message is one single line
    }

    // Requests (Java -> JSON line)

    /**
     * DOCTOR_REGISTRATION: the account and the doctor data in one request. The server creates the account as
     * PENDING_APPROVAL: the doctor can log in after the administrator approves it.
     */
    public String toJsonDoctorRegistration(String username, String password, String name, String surname, String email,
                                           DoctorSpecialty doctorSpecialty, Gender gender) {
        JsonObject data = new JsonObject();
        data.addProperty("username", username);
        data.addProperty("password", password);
        data.addProperty("name", name);
        data.addProperty("surname", surname);
        data.addProperty("email", email);
        data.addProperty("doctorSpecialty", doctorSpecialty.name());
        data.addProperty("gender", gender.name());
        return buildRequest(DOCTOR_REGISTRATION, data);
    }

    /** DOCTOR_LOGIN: {username, password} */
    public String toJsonDoctorLogin(String username, String password) {
        JsonObject data = new JsonObject();
        data.addProperty("username", username);
        data.addProperty("password", password);
        return buildRequest(DOCTOR_LOGIN, data);
    }

    /** GET_ASSIGNED_PATIENTS: empty data (the server knows the doctor of this connection) */
    public String toJsonGetAssignedPatients() {
        return buildRequest(GET_ASSIGNED_PATIENTS, new JsonObject());
    }

    /** GET_PATIENT_SIGNS_AND_SYMPTOMS: {patientID} */
    public String toJsonGetPatientSignsAndSymptoms(int patientID) {
        return buildRequest(GET_PATIENT_SIGNS_AND_SYMPTOMS, patientIDData(patientID));
    }

    /** GET_PATIENT_MONITORING_SESSIONS: {patientID} */
    public String toJsonGetPatientMonitoringSessions(int patientID) {
        return buildRequest(GET_PATIENT_MONITORING_SESSIONS, patientIDData(patientID));
    }

    /** GET_MONITORING_SIGNAL: {monitoringSessionID, signal}, where signal is ECG or EMG */
    public String toJsonGetMonitoringSignal(int monitoringSessionID, SignalMeasured signal) {
        if (signal != SignalMeasured.ECG && signal != SignalMeasured.EMG) {
            throw new IllegalArgumentException("Only an ECG or an EMG signal can be requested");
        }
        JsonObject data = new JsonObject();
        data.addProperty("monitoringSessionID", monitoringSessionID);
        data.addProperty("signal", signal.name());
        return buildRequest(GET_MONITORING_SIGNAL, data);
    }

    /** SUBMIT_FEEDBACK: {monitoringSessionID, feedback}. Line breaks in the comment are escaped by Gson as \n */
    public String toJsonSubmitFeedback(int monitoringSessionID, String feedback) {
        JsonObject data = new JsonObject();
        data.addProperty("monitoringSessionID", monitoringSessionID);
        data.addProperty("feedback", feedback);
        return buildRequest(SUBMIT_FEEDBACK, data);
    }

    //Answers (JSON line -> Java)

    /** @return the doctorID of the new account */
    public int fromJsonDoctorRegistration(String json) throws DoctorProtocolException, RequestRejectedException {
        JsonObject data = requireDataObject(readOkData(json, DOCTOR_REGISTRATION));
        return requireInt(data, "doctorID", 1, Integer.MAX_VALUE);
    }

    /** @return the logged-in doctor */
    public Doctor fromJsonDoctorLogin(String json) throws DoctorProtocolException, RequestRejectedException {
        JsonObject data = requireDataObject(readOkData(json, DOCTOR_LOGIN));
        requireInt(data, "doctorID", 1, Integer.MAX_VALUE);
        requireText(data, "name");
        requireText(data, "surname");
        Doctor doctor = convert(data, Doctor.class, "the doctor");
        // Gson gives null (not an error) for an enum name it does not know, so we check them here
        requireNotNull(doctor.getDoctorSpecialty(), "doctorSpecialty");
        requireNotNull(doctor.getGender(), "gender");
        requireNotNull(doctor.getStatus(), "status");
        return doctor;
    }

    /** @return the patients that chose the doctor, each one with its monitoring sessions */
    public List<Patient> fromJsonGetAssignedPatients(String json) throws DoctorProtocolException, RequestRejectedException {
        JsonArray array = requireDataArray(readOkData(json, GET_ASSIGNED_PATIENTS));
        List<Patient> patients = new ArrayList<>();
        for (JsonElement element : array) {
            JsonObject object = requireObject(element, "patient");
            requireInt(object, "patientID", 1, Integer.MAX_VALUE);
            requireText(object, "name");
            requireText(object, "surname");
            if (object.has("monitoringSessionList")) {
                for (JsonElement session : requireArray(object, "monitoringSessionList")) {
                    checkSessionFields(requireObject(session, "monitoring session"));
                }
            }
            Patient patient = convert(object, Patient.class, "a patient");
            requireNotNull(patient.getGender(), "gender");
            for (MonitoringSession session : patient.getMonitoringSessionList()) {
                checkSessionEnums(session);
            }
            patients.add(patient);
        }
        return patients;
    }

    /** @return the questionnaires of one patient (the server sends the newest first) */
    public List<SignsAndSymptoms> fromJsonGetPatientSignsAndSymptoms(String json)
            throws DoctorProtocolException, RequestRejectedException {
        JsonArray array = requireDataArray(readOkData(json, GET_PATIENT_SIGNS_AND_SYMPTOMS));
        List<SignsAndSymptoms> questionnaires = new ArrayList<>();
        for (JsonElement element : array) {
            JsonObject object = requireObject(element, "questionnaire");
            requireInt(object, "signsAndSymptomsID", 1, Integer.MAX_VALUE);
            requireInt(object, "patientID", 1, Integer.MAX_VALUE);
            for (String level : new String[]{"ticSeverityLevel", "stressLevel", "fatigueLevel", "dailyLifeInterferenceLevel"}) {
                requireInt(object, level, 1, 5);
            }
            for (String answer : new String[]{"hasMotorTics", "hasVocalTics", "hasMuscleTension", "hasPremonitoryUrge"}) {
                requireBoolean(object, answer);
            }
            questionnaires.add(convert(object, SignsAndSymptoms.class, "a questionnaire"));
        }
        return questionnaires;
    }

    /** @return the monitoring sessions of one patient (the server sends the newest first) */
    public List<MonitoringSession> fromJsonGetPatientMonitoringSessions(String json)
            throws DoctorProtocolException, RequestRejectedException {
        JsonArray array = requireDataArray(readOkData(json, GET_PATIENT_MONITORING_SESSIONS));
        List<MonitoringSession> sessions = new ArrayList<>();
        for (JsonElement element : array) {
            JsonObject object = requireObject(element, "monitoring session");
            checkSessionFields(object);
            MonitoringSession session = convert(object, MonitoringSession.class, "a monitoring session");
            checkSessionEnums(session);
            sessions.add(session);
        }
        return sessions;
    }

    /**
     * @return the signal with its raw values. The values are read one by one (not with Gson) so that each one can
     * be checked: whole numbers between 0 and 1023.
     */
    public SignalRecording fromJsonGetMonitoringSignal(String json) throws DoctorProtocolException, RequestRejectedException {
        JsonObject data = requireDataObject(readOkData(json, GET_MONITORING_SIGNAL));
        int monitoringSessionID = requireInt(data, "monitoringSessionID", 1, Integer.MAX_VALUE);
        int samplingFrequency = requireInt(data, "samplingFrequency", 1, 10000);
        SignalMeasured signal;
        try {
            signal = SignalMeasured.valueOf(requireText(data, "signal"));
        } catch (IllegalArgumentException e) {
            throw new DoctorProtocolException("Unknown signal in the answer: " + data.get("signal"));
        }
        if (signal != SignalMeasured.ECG && signal != SignalMeasured.EMG) {
            throw new DoctorProtocolException("The signal of the answer must be ECG or EMG");
        }

        JsonArray array = requireArray(data, "values");
        int[] values = new int[array.size()];
        for (int i = 0; i < values.length; i++) {
            values[i] = toInt(array.get(i), "values", 0, MAX_SAMPLE_VALUE);
        }
        return new SignalRecording(monitoringSessionID, signal, samplingFrequency, values);
    }

    /** SUBMIT_FEEDBACK has no data: an OK answer is enough */
    public void fromJsonSubmitFeedback(String json) throws DoctorProtocolException, RequestRejectedException {
        readOkData(json, SUBMIT_FEEDBACK);
    }

    //Private helpers

    private String buildRequest(String action, JsonObject data) {
        JsonObject request = new JsonObject();
        request.addProperty("type", REQUEST);
        request.addProperty("action", action);
        request.add("data", data);
        return gson.toJson(request); // one line: Gson escapes any line break inside the texts
    }

    private static JsonObject patientIDData(int patientID) {
        JsonObject data = new JsonObject();
        data.addProperty("patientID", patientID);
        return data;
    }

    /**
     * Checks the common part of an answer.
     * @return the "data" of an OK answer (null if the answer has no data)
     * @throws RequestRejectedException if the status is ERROR (with the "info" of the server)
     * @throws DoctorProtocolException  if the answer is not a valid answer to this action
     */
    private JsonElement readOkData(String json, String expectedAction) throws DoctorProtocolException, RequestRejectedException {
        if (json == null || json.isBlank()) {
            throw new DoctorProtocolException("The answer of the server is empty");
        }
        JsonObject response;
        try {
            JsonElement element = JsonParser.parseString(json);
            if (!element.isJsonObject()) {
                throw new DoctorProtocolException("The answer of the server is not a JSON object");
            }
            response = element.getAsJsonObject();
        } catch (JsonParseException e) {
            throw new DoctorProtocolException("The answer of the server is not valid JSON", e);
        }

        for (String key : response.keySet()) {
            if (!RESPONSE_FIELDS.contains(key)) {
                throw new DoctorProtocolException("Unexpected field in the answer of the server: " + key);
            }
        }
        if (!RESPONSE.equals(requireText(response, "type"))) {
            throw new DoctorProtocolException("The type of a server message must be " + RESPONSE);
        }
        String action = requireText(response, "action");
        if (!expectedAction.equals(action)) {
            throw new DoctorProtocolException("Expected the answer to " + expectedAction + " but received " + action);
        }
        String status = requireText(response, "status");
        if (ERROR.equals(status)) {
            JsonElement info = response.get("info");
            boolean hasInfo = info != null && info.isJsonPrimitive() && info.getAsJsonPrimitive().isString();
            throw new RequestRejectedException(action, hasInfo ? info.getAsString() : "Unknown server error");
        }
        if (!OK.equals(status)) {
            throw new DoctorProtocolException("Unknown status in the answer of the server: " + status);
        }
        return response.get("data");
    }

    private static JsonObject requireDataObject(JsonElement data) throws DoctorProtocolException {
        if (data == null || !data.isJsonObject()) {
            throw new DoctorProtocolException("The data of the answer must be a JSON object");
        }
        return data.getAsJsonObject();
    }

    private static JsonArray requireDataArray(JsonElement data) throws DoctorProtocolException {
        if (data == null || !data.isJsonArray()) {
            throw new DoctorProtocolException("The data of the answer must be a JSON array");
        }
        return data.getAsJsonArray();
    }

    private static JsonObject requireObject(JsonElement element, String description) throws DoctorProtocolException {
        if (element == null || !element.isJsonObject()) {
            throw new DoctorProtocolException("Each " + description + " must be a JSON object");
        }
        return element.getAsJsonObject();
    }

    private static JsonArray requireArray(JsonObject object, String field) throws DoctorProtocolException {
        JsonElement value = object.get(field);
        if (value == null || !value.isJsonArray()) {
            throw new DoctorProtocolException("The field " + field + " must be a JSON array");
        }
        return value.getAsJsonArray();
    }

    private static String requireText(JsonObject object, String field) throws DoctorProtocolException {
        JsonElement value = object.get(field);
        if (value == null || !value.isJsonPrimitive() || !value.getAsJsonPrimitive().isString()
                || value.getAsString().isBlank()) {
            throw new DoctorProtocolException("The field " + field + " must be a text");
        }
        return value.getAsString();
    }

    private static int requireInt(JsonObject object, String field, int min, int max) throws DoctorProtocolException {
        JsonElement value = object.get(field);
        if (value == null) {
            throw new DoctorProtocolException("The field " + field + " is missing");
        }
        return toInt(value, field, min, max);
    }

    private static int toInt(JsonElement value, String field, int min, int max) throws DoctorProtocolException {
        if (!value.isJsonPrimitive() || !value.getAsJsonPrimitive().isNumber()) {
            throw new DoctorProtocolException("The field " + field + " must be a whole number");
        }
        int number;
        try {
            number = value.getAsBigDecimal().intValueExact(); // fails with 2.5 instead of rounding it
        } catch (ArithmeticException | NumberFormatException e) {
            throw new DoctorProtocolException("The field " + field + " must be a whole number", e);
        }
        if (number < min || number > max) {
            throw new DoctorProtocolException("The field " + field + " is out of range: " + number);
        }
        return number;
    }

    private static void requireBoolean(JsonObject object, String field) throws DoctorProtocolException {
        JsonElement value = object.get(field);
        if (value == null || !value.isJsonPrimitive() || !value.getAsJsonPrimitive().isBoolean()) {
            throw new DoctorProtocolException("The field " + field + " must be true or false");
        }
    }

    private static void requireNotNull(Object value, String field) throws DoctorProtocolException {
        if (value == null) {
            throw new DoctorProtocolException("The field " + field + " is missing or has an unknown value");
        }
    }

    /** The fields that the doctor application needs in every monitoring session */
    private static void checkSessionFields(JsonObject session) throws DoctorProtocolException {
        requireInt(session, "monitoringSessionID", 1, Integer.MAX_VALUE);
        requireInt(session, "patientID", 1, Integer.MAX_VALUE);
        requireText(session, "monitoringState");
        requireText(session, "signalMeasured");
    }

    private static void checkSessionEnums(MonitoringSession session) throws DoctorProtocolException {
        requireNotNull(session.getMonitoringState(), "monitoringState");
        requireNotNull(session.getSignalMeasured(), "signalMeasured");
    }

    /** Gson conversion; any problem (wrong type, wrong date) becomes a DoctorProtocolException */
    private <T> T convert(JsonElement element, Class<T> type, String description) throws DoctorProtocolException {
        try {
            return gson.fromJson(element, type);
        } catch (RuntimeException e) { // JsonParseException, DateTimeParseException, IllegalStateException
            throw new DoctorProtocolException("The answer of the server has an invalid value in " + description, e);
        }
    }
}


