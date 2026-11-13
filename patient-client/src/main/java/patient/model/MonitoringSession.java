package patient.model;

import java.time.LocalDateTime;

/**
 * This class represents a patient's clinical monitoring session.
 * One patient can have several monitoring sessions.
 */
public class MonitoringSession {
    private final int monitoringSessionID;
    private final int patientId;
    private final LocalDateTime startTime; //YY-MM-DD:hours:minutes
    private LocalDateTime endTime; // not final because it can be null when the patient starts recording
    //and receive a value when the recording finishes => should be mutable
    private MonitoringState monitoringState;

    public MonitoringSession(int monitoringSessionID, int patientId, LocalDateTime startTime, LocalDateTime endTime,
                             MonitoringState monitoringState) {
        this.monitoringSessionID = monitoringSessionID;
        this.patientId = patientId;
        this.startTime = startTime;
        this.endTime = endTime;
        this.monitoringState = monitoringState;
    }

    public MonitoringState getMonitoringState() {
        return monitoringState;
    }

    public int getMonitoringSessionID() {
        return monitoringSessionID;
    }

    public int getPatientId() {
        return patientId;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }
}
