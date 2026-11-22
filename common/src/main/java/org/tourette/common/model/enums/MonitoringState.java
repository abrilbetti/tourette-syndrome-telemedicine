package org.tourette.common.model.enums;

/**
 * Enum that represents the states of a monitoring session, not the states of a BITalino device.
 */
public enum MonitoringState {
    PENDING_MONITORING, IN_PROGRESS_MONITORING, COMPLETED_MONITORING, FAILED_MONITORING, CANCELLED_MONITORING;
    /*
    * NOTE:
    * PENDING_MONITORING: represents the state in which a questionnaire has been submitted but the monitoring hasn't started yet
    * IN_PROGRESS_MONITORING: represents the state in which the questionnaire has been successfully submitted and the patient
    * starts the monitoring
    * COMPLETED_MONITORING: represents the state in which the monitoring has been successfully submitted and the is patient
    * now waiting for its doctor's feedback
    * FAILED_MONITORING: represents the state in which an error occurred during monitoring
    * CANCELLED_MONITORING: represents the state in which the patient cancelled a monitoring session
    * */
}

// TODO TRANSITIONING TO WAITING_FOR_FEEDBACK REQUIRES SUCCESSFULLY SUBMISSION OF THE MONITORING TO THE SERVER, SO THAT THE DOCTOR CAN RECEIVE IT
