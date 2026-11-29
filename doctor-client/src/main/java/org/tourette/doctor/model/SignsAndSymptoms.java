package org.tourette.doctor.model;

import java.time.LocalDateTime;

/**
 * A signs and symptoms questionnaire that a patient sent before a monitoring (GET_PATIENT_SIGNS_AND_SYMPTOMS).
 * The four levels go from 1 (low) to 5 (high). reportedAt is the date and time when the server received it.
 * The field names are exactly the same as in the server's SignsAndSymptoms class (Gson matches them by name).
 */
public class SignsAndSymptoms {

    private final int signsAndSymptomsID;
    private final int patientID;

    // tic activity
    private final boolean hasMotorTics;
    private final boolean hasVocalTics;
    private final int ticSeverityLevel;

    // physical symptoms
    private final boolean hasMuscleTension;
    private final boolean hasPremonitoryUrge;

    // factors
    private final int stressLevel;
    private final int fatigueLevel;
    private final int dailyLifeInterferenceLevel;

    private final LocalDateTime reportedAt;

    /**
     * Complete constructor (Gson does not need it, but the tests and the views use it).
     */
    public SignsAndSymptoms(int signsAndSymptomsID, int patientID, boolean hasMotorTics, boolean hasVocalTics,
                            int ticSeverityLevel, boolean hasMuscleTension, boolean hasPremonitoryUrge,
                            int stressLevel, int fatigueLevel, int dailyLifeInterferenceLevel,
                            LocalDateTime reportedAt) {
        this.signsAndSymptomsID = signsAndSymptomsID;
        this.patientID = patientID;
        this.hasMotorTics = hasMotorTics;
        this.hasVocalTics = hasVocalTics;
        this.ticSeverityLevel = ticSeverityLevel;
        this.hasMuscleTension = hasMuscleTension;
        this.hasPremonitoryUrge = hasPremonitoryUrge;
        this.stressLevel = stressLevel;
        this.fatigueLevel = fatigueLevel;
        this.dailyLifeInterferenceLevel = dailyLifeInterferenceLevel;
        this.reportedAt = reportedAt;
    }

    public int getSignsAndSymptomsID() {
        return signsAndSymptomsID;
    }

    public int getPatientID() {
        return patientID;
    }

    public boolean getHasMotorTics() {
        return hasMotorTics;
    }

    public boolean getHasVocalTics() {
        return hasVocalTics;
    }

    public int getTicSeverityLevel() {
        return ticSeverityLevel;
    }

    public boolean getHasMuscleTension() {
        return hasMuscleTension;
    }

    public boolean getHasPremonitoryUrge() {
        return hasPremonitoryUrge;
    }

    public int getStressLevel() {
        return stressLevel;
    }

    public int getFatigueLevel() {
        return fatigueLevel;
    }

    public int getDailyLifeInterferenceLevel() {
        return dailyLifeInterferenceLevel;
    }

    public LocalDateTime getReportedAt() {
        return reportedAt;
    }
}