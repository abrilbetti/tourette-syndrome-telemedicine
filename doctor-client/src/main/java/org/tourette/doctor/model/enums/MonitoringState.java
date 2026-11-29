package org.tourette.doctor.model.enums;

/**
 * State of a monitoring session (the same names as in the server and in the patient application).
 * <ul>
 *     <li>PENDING_MONITORING / IN_PROGRESS_MONITORING: used inside the patient application.</li>
 *     <li>PENDING_SUBMISSION: the session is saved but the server has not received all its signal blocks yet.</li>
 *     <li>COMPLETED_MONITORING: the server has all the signals of the session: the doctor can review it.</li>
 *     <li>FAILED_MONITORING: the submission stopped in the middle (for example, the patient disconnected).</li>
 *     <li>CANCELLED_MONITORING: the patient cancelled the monitoring.</li>
 * </ul>
 */
public enum MonitoringState {
    PENDING_MONITORING, IN_PROGRESS_MONITORING, PENDING_SUBMISSION, COMPLETED_MONITORING, FAILED_MONITORING,
    CANCELLED_MONITORING
}

