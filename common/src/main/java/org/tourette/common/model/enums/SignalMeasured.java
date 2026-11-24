package org.tourette.common.model.enums;

public enum SignalMeasured {
    ECG, EMG, BOTH, NONE; // TODO SHOULD WE HAVE A THIRD VALUE THAT IS FOR EXAMPLE NONE AND IT IS USED TO INITIALLY CREATE MONITORING SESSION OBJECTS
    // and then the signalMeasured field is set to whatever signal the user wants to measure they specify it???
}
