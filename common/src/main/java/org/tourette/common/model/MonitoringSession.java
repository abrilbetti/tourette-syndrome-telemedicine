package org.tourette.common.model;

import org.tourette.common.model.enums.MonitoringState;
import org.tourette.common.model.enums.SignalMeasured;

import java.time.LocalDateTime;

/**
 * This class represents a patient's clinical monitoring session.
 * One patient can have several monitoring sessions.
 */
public class MonitoringSession {
    private final int monitoringSessionID;
    private final int patientID;
    private final LocalDateTime startTime; //YY-MM-DD:hours:minutes
    private LocalDateTime endTime; // not final because it can be null when the patient starts recording
    //and receive a value when the recording finishes => should be mutable
    private MonitoringState monitoringState;
    private SignalMeasured signalMeasured;
    private final int signsAndSymptomsID;

    /**
     * Constructor for the MonitoringSession class that initialises all the attributes (which are received as parameter)
     * except for the signalMeasured, which is manually set to NONE because the user has not already introduced what signal
     * they are going to measure.
     * @param monitoringSessionID integer variable that stores the ID of the session
     * @param patientID integer variable that stores the patient's ID
     * @param startTime LocalDateTime variable that stores the starting time of the session
     * @param endTime LocalDateTime variable that stores the ending time of the session
     * @param monitoringState MonitoringState variable that stores the state of the session (whether it was successful, it is ongoing, etc.
     * @param signsAndSymptomsID the ID of the SignsAndSymptoms object it has associated.
     */
    public MonitoringSession(int monitoringSessionID, int patientID, LocalDateTime startTime, LocalDateTime endTime,
                             MonitoringState monitoringState, int signsAndSymptomsID) {
        this.monitoringSessionID = monitoringSessionID;
        this.patientID = patientID;
        this.startTime = startTime;
        this.endTime = endTime;
        this.monitoringState = monitoringState;
        this.signalMeasured = SignalMeasured.NONE;
        this.signsAndSymptomsID = signsAndSymptomsID;
    }

    /**
     * Constructor for the MonitoringSession class that initialises all the attributes (which are received as parameter.
     * In this case, the signal measured is also received as parameter. This constructor may be used when retrieving finished
     * sessions from the database (where this variable has an already assigned value)
     * @param monitoringSessionID integer variable that stores the ID of the session
     * @param patientID integer variable that stores the patient's ID
     * @param startTime LocalDateTime variable that stores the starting time of the session
     * @param endTime LocalDateTime variable that stores the ending time of the session
     * @param monitoringState MonitoringState variable that stores the state of the session (whether it was successful, it is ongoing, etc.
     * @param signsAndSymptomsID the ID of the SignsAndSymptoms object it has associated.
     * @param signalMeasured SignalMeasured variable that stores the type of measure that was measured (either ECG, EMG or NONE if there was a mistake)
     */
    public MonitoringSession(int monitoringSessionID, int patientID, LocalDateTime startTime, LocalDateTime endTime,
                             MonitoringState monitoringState, SignalMeasured signalMeasured, int signsAndSymptomsID) {
        this.monitoringSessionID = monitoringSessionID;
        this.patientID = patientID;
        this.startTime = startTime;
        this.endTime = endTime;
        this.monitoringState = monitoringState;
        this.signalMeasured = signalMeasured;
        this.signsAndSymptomsID = signsAndSymptomsID;
    }

    public MonitoringState getMonitoringState() {
        return monitoringState;
    }

    public int getMonitoringSessionID() {
        return monitoringSessionID;
    }

    public int getPatientID() {
        return patientID;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public SignalMeasured getSignalMeasured() {
        return signalMeasured;
    }

    public int getSignsAndSymptomsID() {
        return signsAndSymptomsID;
    }
}
