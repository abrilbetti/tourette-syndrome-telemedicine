package org.tourette.common.model.enums;

/**
 * This enum is used to determine the status of the account of Doctors. This is due to the role of the admin where
 * he/she is in charge of accepting Doctors registration in the application (to avoid anybody from registering as a doctor).
 * This makes our application more secure and robust.
 */
public enum AccountStatus {
    PENDING_APPROVAL, APPROVED;
}
