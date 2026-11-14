package org.tourette.common.model;

import java.time.LocalDateTime;

/**
 * This class represents the notifications either sent between users or by the application.
 */
public class Notification {

    private final int notificationID;
    private final int patientID;
    private final int doctorID;
    private final String title;
    private final String message;
    private final LocalDateTime timestamp;
    private final NotificationType type;
    private boolean isRead;

    private static int notificationCounter;

    /**
     * Constructor of the Notification class where all the attributes are set to the values received as parameters except
     * for the notificationID which is set calling the specific method that was generated for that purpose and ensures
     * a unique assignment of IDs to the class' objects.
     * @param patientID integer that stores the ID of the patient.
     * @param doctorID integer that stores the ID of the doctor.
     * @param title string that stores the title of the message.
     * @param message string that stores the body of the message.
     * @param timestamp LocalDateTime that stores the emission date and time.
     * @param type NotificationType variable that stores the type of message.
     */
    public Notification(int patientID, int doctorID, String title, String message, LocalDateTime timestamp, NotificationType type) {
        this.notificationID = generateNotificationID();
        this.patientID = patientID;
        this.doctorID = doctorID;
        this.title = title;
        this.message = message;
        this.timestamp = timestamp;
        this.type = type;
        this.isRead = false;

        /* TODO MAYBE IF EITHER THE PATIENTID OR DOCTOR ID ARE == -1 IT IS BECAUSE EITHER THE SENDER OR THE RECEIVER ARE
        THE APP !!! --> or should I not state the patientID and doctorID to be final and should I create a specific constructor
        where these fields are set to -1? Like this:

        public Notification(int patientID, String title, String message, LocalDateTime timestamp, NotificationType type) {
        this.notificationID = generateNotificationID();
        this.patientID = patientID;
        this.doctorID = -1; // in this case the app is sending a message to the patient
        this.title = title;
        this.message = message;
        this.timestamp = timestamp;
        this.type = type;
        this.isRead = false;

         */
    }

    /**
     * Method that generates a unique notification ID for each notification. It does it increasingly.
     * @return the generated notification ID.
     */
    private static int generateNotificationID(){
        notificationCounter++;
        return notificationCounter;
    }

    public int getPatientID() {
        return patientID;
    }

    public int getDoctorID() {
        return doctorID;
    }

    public String getTitle() {
        return title;
    }

    public String getMessage() {
        return message;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public NotificationType getType() {
        return type;
    }

    public boolean isRead() {
        return isRead;
    }

    public void setRead(boolean read) {
        isRead = read;
    }
}
