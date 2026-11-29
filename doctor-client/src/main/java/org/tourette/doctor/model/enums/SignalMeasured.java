package org.tourette.doctor.model.enums;

/**
 * Physiological signals of a monitoring session (the same names as in the server).
 * EMG is recorded on BITalino channel A1 and ECG on channel A2; BOTH means that the session has the two signals.
 */
public enum SignalMeasured {
    ECG, EMG, BOTH, NONE
}