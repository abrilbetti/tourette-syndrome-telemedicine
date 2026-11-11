package patient.model;

import java.time.LocalDateTime;

/**
 * This class represents a patient's clinical monitoring session.
 * One patient can have several monitoring sessions.
 */
public class MonitoringSession {
    private final int monitoringSessionId;
    private final int patientId;
    private final LocalDateTime startTime; //YY-MM-DD:hours:minutes
    private LocalDateTime endTime; // not final because it can be null when the patient starts recording
    //and receive a value when the recording finishes => should be mutable
    private MonitoringState monitoringState;

    public MonitoringSession(int monitoringSessionId, int patientId, LocalDateTime startTime, LocalDateTime endTime,
                             MonitoringState monitoringState) {
        this.monitoringSessionId = monitoringSessionId;
        this.patientId = patientId;
        this.startTime = startTime;
        this.endTime = endTime;
        this.monitoringState = monitoringState;
    }

    public MonitoringState getMonitoringState() {
        return monitoringState;
    }

}
