package org.tourette.common.model;

/**
 * Represents the signs and symptoms reported by a patient before starting a physiological monitoring session.
 */
public class SignsAndSymptoms {
    // NOTE: we created this lass in the common module because this object will be used in the rest of the modules
    // Tic activity
    private boolean hasMotorTics;
    private boolean hasVocalTics;
    private int ticSeverityLevel;

    // Physical symptoms
    private boolean hasMuscleTension;
    private boolean hasPremonitoryUrge;

    // Contextual factors
    private int stressLevel;
    private int fatigueLevel;
    private int dailyLifeInterferenceLevel;

    /**
     * Fully parametrized constructor.
     * @param hasMotorTics if a patient has motor tics or not
     * @param hasVocalTics if a patient has vocal tics or not
     * @param ticSeverityLevel level from 1 (low) to 5 (high) of tic severity after a tic
     * @param hasMuscleTension if a patient has muscle tension
     * @param hasPremonitoryUrge if a patient has premonitory urge (uncomfortable physical sensation right before a tic happens)
     * @param stressLevel level of stress from 1 (low) to 5 (high) during tics
     * @param fatigueLevel level of fatigue from 1 (low) to 5 (high) after tics
     * @param dailyLifeInterferenceLevel level of daily life interference from 1 (low) to 5 (high) due to tics
     */
    public SignsAndSymptoms(boolean hasMotorTics, boolean hasVocalTics, int ticSeverityLevel, boolean hasMuscleTension,
                            boolean hasPremonitoryUrge, int stressLevel, int fatigueLevel, int dailyLifeInterferenceLevel) {
        this.hasMotorTics = hasMotorTics;
        this.hasVocalTics = hasVocalTics;
        this.ticSeverityLevel = ticSeverityLevel;
        this.hasMuscleTension = hasMuscleTension;
        this.hasPremonitoryUrge = hasPremonitoryUrge;
        this.stressLevel = stressLevel;
        this.fatigueLevel = fatigueLevel;
        this.dailyLifeInterferenceLevel = dailyLifeInterferenceLevel;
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
}
