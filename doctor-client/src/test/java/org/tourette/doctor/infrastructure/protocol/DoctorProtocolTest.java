package org.tourette.doctor.infrastructure.protocol;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;
import org.tourette.doctor.exceptions.DoctorProtocolException;
import org.tourette.doctor.exceptions.RequestRejectedException;
import org.tourette.doctor.model.Doctor;
import org.tourette.doctor.model.MonitoringSession;
import org.tourette.doctor.model.Patient;
import org.tourette.doctor.model.SignalRecording;
import org.tourette.doctor.model.SignsAndSymptoms;
import org.tourette.doctor.model.enums.AccountStatus;
import org.tourette.doctor.model.enums.DoctorSpecialty;
import org.tourette.doctor.model.enums.Gender;
import org.tourette.doctor.model.enums.MonitoringState;
import org.tourette.doctor.model.enums.SignalMeasured;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests of DoctorProtocol without network: the requests it writes and how it reads correct, rejected and wrong
 * answers. The answers are written by hand exactly as the server's ServerProtocol writes them.
 */
class DoctorProtocolTest {

    private final DoctorProtocol protocol = new DoctorProtocol();

    @Test
    void requestsAreOneJsonLineWithTypeActionAndData() {
        String request = protocol.toJsonSubmitFeedback(7, "First line\nSecond line");
        assertFalse(request.contains("\n"), "A request must be one single line");

        JsonObject json = JsonParser.parseString(request).getAsJsonObject();
        assertEquals(Set.of("type", "action", "data"), json.keySet());
        assertEquals("REQUEST", json.get("type").getAsString());
        assertEquals("SUBMIT_FEEDBACK", json.get("action").getAsString());
        assertEquals(7, json.getAsJsonObject("data").get("monitoringSessionID").getAsInt());
        assertEquals("First line\nSecond line", json.getAsJsonObject("data").get("feedback").getAsString());

        JsonObject registration = JsonParser.parseString(protocol.toJsonDoctorRegistration("dr.perez", "Tics2026!",
                "Juan", "Perez", "juan@tictrack.demo", DoctorSpecialty.NEUROLOGY, Gender.MALE)).getAsJsonObject();
        assertEquals("NEUROLOGY", registration.getAsJsonObject("data").get("doctorSpecialty").getAsString());
        assertFalse(registration.getAsJsonObject("data").has("doctorID"), "The ID is given by the server");

        assertThrows(IllegalArgumentException.class, () -> protocol.toJsonGetMonitoringSignal(7, SignalMeasured.BOTH));
    }

    @Test
    void loginAnswerBecomesADoctor() throws Exception {
        Doctor doctor = protocol.fromJsonDoctorLogin("{\"type\":\"RESPONSE\",\"action\":\"DOCTOR_LOGIN\",\"status\":\"OK\","
                + "\"data\":{\"doctorID\":4,\"name\":\"Juan\",\"surname\":\"Perez\",\"email\":\"juan@tictrack.demo\","
                + "\"doctorSpecialty\":\"NEUROLOGY\",\"gender\":\"MALE\",\"status\":\"APPROVED\"}}");
        assertEquals(4, doctor.getDoctorID());
        assertEquals("Dr. Juan Perez", doctor.getDisplayName());
        assertEquals(DoctorSpecialty.NEUROLOGY, doctor.getDoctorSpecialty());
        assertEquals(AccountStatus.APPROVED, doctor.getStatus());
    }

    @Test
    void errorAnswerGivesTheInfoOfTheServer() {
        RequestRejectedException e = assertThrows(RequestRejectedException.class, () -> protocol.fromJsonDoctorLogin(
                "{\"type\":\"RESPONSE\",\"action\":\"DOCTOR_LOGIN\",\"status\":\"ERROR\","
                        + "\"info\":\"Your account is waiting for the approval of the administrator\"}"));
        assertEquals("Your account is waiting for the approval of the administrator", e.getMessage());
        assertEquals("DOCTOR_LOGIN", e.getAction());

        RequestRejectedException noInfo = assertThrows(RequestRejectedException.class, () -> protocol.fromJsonSubmitFeedback(
                "{\"type\":\"RESPONSE\",\"action\":\"SUBMIT_FEEDBACK\",\"status\":\"ERROR\"}"));
        assertEquals("Unknown server error", noInfo.getMessage());
    }

    @Test
    void answersThatBreakTheProtocolAreRejected() {
        // Not JSON, wrong type, answer to another action, unknown field, unknown status
        assertThrows(DoctorProtocolException.class, () -> protocol.fromJsonSubmitFeedback("hello"));
        assertThrows(DoctorProtocolException.class, () -> protocol.fromJsonSubmitFeedback(null));
        assertThrows(DoctorProtocolException.class, () -> protocol.fromJsonSubmitFeedback(
                "{\"type\":\"REQUEST\",\"action\":\"SUBMIT_FEEDBACK\",\"status\":\"OK\"}"));
        assertThrows(DoctorProtocolException.class, () -> protocol.fromJsonSubmitFeedback(
                "{\"type\":\"RESPONSE\",\"action\":\"DOCTOR_LOGIN\",\"status\":\"OK\"}"));
        assertThrows(DoctorProtocolException.class, () -> protocol.fromJsonSubmitFeedback(
                "{\"type\":\"RESPONSE\",\"action\":\"SUBMIT_FEEDBACK\",\"status\":\"OK\",\"errorCode\":3}"));
        assertThrows(DoctorProtocolException.class, () -> protocol.fromJsonSubmitFeedback(
                "{\"type\":\"RESPONSE\",\"action\":\"SUBMIT_FEEDBACK\",\"status\":\"MAYBE\"}"));

        // OK answer without the data that the action needs
        assertThrows(DoctorProtocolException.class, () -> protocol.fromJsonGetAssignedPatients(
                "{\"type\":\"RESPONSE\",\"action\":\"GET_ASSIGNED_PATIENTS\",\"status\":\"OK\"}"));
        // An enum name that the doctor application does not know (Gson alone would give null)
        assertThrows(DoctorProtocolException.class, () -> protocol.fromJsonGetPatientMonitoringSessions(
                okArray("GET_PATIENT_MONITORING_SESSIONS", "{\"monitoringSessionID\":1,\"patientID\":2,"
                        + "\"monitoringState\":\"LOST\",\"signalMeasured\":\"ECG\"}")));
        // A level out of the 1-5 scale
        assertThrows(DoctorProtocolException.class, () -> protocol.fromJsonGetPatientSignsAndSymptoms(
                okArray("GET_PATIENT_SIGNS_AND_SYMPTOMS", questionnaireJson(7))));
        // A wrong date
        assertThrows(DoctorProtocolException.class, () -> protocol.fromJsonGetPatientMonitoringSessions(
                okArray("GET_PATIENT_MONITORING_SESSIONS", "{\"monitoringSessionID\":1,\"patientID\":2,"
                        + "\"startTime\":\"yesterday\",\"monitoringState\":\"COMPLETED_MONITORING\",\"signalMeasured\":\"ECG\"}")));
        // A signal value that a 10-bit channel cannot give
        assertThrows(DoctorProtocolException.class, () -> protocol.fromJsonGetMonitoringSignal(
                "{\"type\":\"RESPONSE\",\"action\":\"GET_MONITORING_SIGNAL\",\"status\":\"OK\",\"data\":"
                        + "{\"monitoringSessionID\":1,\"signal\":\"ECG\",\"samplingFrequency\":100,\"values\":[1,2,2000]}}"));
    }

    @Test
    void sessionsKeepTheCommentOfTheDoctorAndTheReceivedSignals() throws Exception {
        List<MonitoringSession> sessions = protocol.fromJsonGetPatientMonitoringSessions(okArray("GET_PATIENT_MONITORING_SESSIONS",
                "{\"monitoringSessionID\":8,\"patientID\":2,\"signsAndSymptomsID\":5,\"startTime\":\"2026-11-29T10:15:30\","
                        + "\"endTime\":\"2026-11-29T10:25:30\",\"monitoringState\":\"COMPLETED_MONITORING\",\"signalMeasured\":\"BOTH\","
                        + "\"ecgSignalReceived\":true,\"emgSignalReceived\":true,\"doctorFeedback\":\"Fewer tics\","
                        + "\"feedbackTime\":\"2026-11-30T09:00:00\"}",
                "{\"monitoringSessionID\":7,\"patientID\":2,\"signsAndSymptomsID\":4,\"startTime\":\"2026-11-28T18:00:00\","
                        + "\"endTime\":\"2026-11-28T18:10:00\",\"monitoringState\":\"COMPLETED_MONITORING\",\"signalMeasured\":\"ECG\","
                        + "\"ecgSignalReceived\":true,\"emgSignalReceived\":false}"));
        assertEquals(2, sessions.size());
        MonitoringSession reviewed = sessions.get(0);
        assertEquals(SignalMeasured.BOTH, reviewed.getSignalMeasured());
        assertEquals(MonitoringState.COMPLETED_MONITORING, reviewed.getMonitoringState());
        assertEquals(600, reviewed.getDurationSeconds());
        assertEquals("Fewer tics", reviewed.getDoctorFeedback());
        assertEquals(LocalDateTime.of(2026, 11, 30, 9, 0), reviewed.getFeedbackTime());
        assertFalse(reviewed.isWaitingForFeedback());
        assertTrue(sessions.get(1).isWaitingForFeedback(), "Signals received and no comment yet");
        assertNull(sessions.get(1).getDoctorFeedback());
    }

    @Test
    void patientsAndQuestionnairesAreRead() throws Exception {
        List<Patient> patients = protocol.fromJsonGetAssignedPatients(okArray("GET_ASSIGNED_PATIENTS",
                "{\"patientID\":2,\"assignedDoctorID\":4,\"name\":\"Ana\",\"surname\":\"Garcia\",\"email\":\"ana@example.com\","
                        + "\"dateOfBirth\":\"2004-03-15\",\"phoneNumber\":\"600123456\",\"gender\":\"FEMALE\","
                        + "\"monitoringSessionList\":[{\"monitoringSessionID\":7,\"patientID\":2,\"signsAndSymptomsID\":4,"
                        + "\"monitoringState\":\"COMPLETED_MONITORING\",\"signalMeasured\":\"ECG\",\"ecgSignalReceived\":true}]}"));
        Patient ana = patients.get(0);
        assertEquals("Ana Garcia", ana.getFullName());
        assertEquals(LocalDate.of(2004, 3, 15), ana.getDateOfBirth());
        assertEquals(1, ana.countSessionsWaitingForFeedback());

        List<SignsAndSymptoms> questionnaires = protocol.fromJsonGetPatientSignsAndSymptoms(
                okArray("GET_PATIENT_SIGNS_AND_SYMPTOMS", questionnaireJson(4)));
        SignsAndSymptoms questionnaire = questionnaires.get(0);
        assertEquals(4, questionnaire.getTicSeverityLevel());
        assertTrue(questionnaire.getHasMotorTics());
        assertEquals(LocalDateTime.of(2026, 11, 29, 10, 5), questionnaire.getReportedAt());
    }

    @Test
    void signalValuesAreReadInOrder() throws Exception {
        SignalRecording recording = protocol.fromJsonGetMonitoringSignal(
                "{\"type\":\"RESPONSE\",\"action\":\"GET_MONITORING_SIGNAL\",\"status\":\"OK\",\"data\":"
                        + "{\"monitoringSessionID\":7,\"signal\":\"EMG\",\"samplingFrequency\":100,\"values\":[0,512,1023]}}");
        assertEquals(SignalMeasured.EMG, recording.getSignal());
        assertEquals(3, recording.getSampleCount());
        assertEquals(512, recording.getRawValue(1));
        assertEquals(0.02, recording.getTimeSeconds(2), 1e-9);
    }

    // Helpers

    private static String okArray(String action, String... elements) {
        return "{\"type\":\"RESPONSE\",\"action\":\"" + action + "\",\"status\":\"OK\",\"data\":["
                + String.join(",", elements) + "]}";
    }

    private static String questionnaireJson(int ticSeverityLevel) {
        return "{\"signsAndSymptomsID\":4,\"patientID\":2,\"hasMotorTics\":true,\"hasVocalTics\":false,"
                + "\"ticSeverityLevel\":" + ticSeverityLevel + ",\"hasMuscleTension\":true,\"hasPremonitoryUrge\":false,"
                + "\"stressLevel\":3,\"fatigueLevel\":2,\"dailyLifeInterferenceLevel\":5,\"reportedAt\":\"2026-11-29T10:05:00\"}";
    }
}
