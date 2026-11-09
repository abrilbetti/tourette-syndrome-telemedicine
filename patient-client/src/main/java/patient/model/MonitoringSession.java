package patient.model;

import java.time.LocalDate;

/**
 * This class represents the clinical monitoring session.
 * One patient can have several monitoring sessions.
 */
public class MonitoringSession {
    private final int patientId;
    private final LocalDate startTime;
    private final LocalDate endTime;

    public MonitoringSession(int patientId, LocalDate startTime, LocalDate endTime) {
        this.patientId = patientId;
        this.startTime = startTime;
        this.endTime = endTime;
    }
}
