package org.tourette.common.model;

import org.tourette.common.model.enums.Gender;

import java.time.LocalDate;

/**
 * The personal data of a patient, exactly as it travels between the server and the patient app
 * <p>
 * It is a immutable <b>record</b> (a "data transfer object"): the server builds it from the
 * database and the patient app turns it into its own {@code Patient} class, which adds the
 * monitoring sessions. Keeping it in common means both sides agree on the same fields
 *
 * @param phone            may be null (it is optional when registering)
 * @param dateOfBirth      may be null (it is optional when registering)
 * @param assignedDoctorId {@link #NO_DOCTOR} until the patient chooses a doctor
 */
public record PatientProfile(int id, String name, String surname, Gender gender, String email,
                             String phone, LocalDate dateOfBirth, int assignedDoctorId) {

    /** Same convention as the patient app's Patient class: -1 means "no doctor chosen yet" */
    public static final int NO_DOCTOR = -1;

    public boolean hasDoctor() {
        return assignedDoctorId != NO_DOCTOR;
    }
}
