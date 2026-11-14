package org.tourette.common.model;

/**
 * This class is an enumerate that aims at classifying the notifications / messages that represent the interaction between
 * the clients (a doctor and a patient, through the server)
 * DOCTOR_FEEDBACK --> when the doctor gives feedback on a patient's monitoring session
 * CLIENT_MESSAGE --> when a client sends a doctor a message
 * SYSTEM_REMINDER --> automatic notifications of the app that are triggered when a user needs to be reminded of something
 * (for example, if patients have not measured themselves in X days or if a doctor has not checked a patient's monitoring
 * session in X days)
 * SYSTEM_ALERT --> messages like "Your personal information was updated successfully"
 */
public enum NotificationType {
    DOCTOR_FEEDBACK, CLIENT_MESSAGE, SYSTEM_REMINDER, SYSTEM_ALERT;
    // TODO see if we use SYSTEM_ALERT or not
}
