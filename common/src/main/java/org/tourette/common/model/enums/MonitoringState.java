package org.tourette.common.model.enums;

/**
 * Enum that represents the states of a monitoring session, not the states of a BITalino device.
 */
public enum MonitoringState {
    RECORDING, WAITING_FOR_FEEDBACK, COMPLETED, FAILED;
}

// TODO TRANSITIONING TO WAITING_FOR_FEEDBACK REQUIRES SUCCESSFULLY SUBMISSION OF THE MONITORING TO THE SERVER, SO THAT THE DOCTOR CAN RECEIVE IT
