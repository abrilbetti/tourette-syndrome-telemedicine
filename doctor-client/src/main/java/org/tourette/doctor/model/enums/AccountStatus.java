package org.tourette.doctor.model.enums;

/**
 * State of a doctor account. A new doctor is PENDING_APPROVAL until the administrator approves it in the server
 * window; only APPROVED doctors can log in. The names must be the same as in the server (Gson sends the names).
 */
public enum AccountStatus {
    PENDING_APPROVAL, APPROVED
}