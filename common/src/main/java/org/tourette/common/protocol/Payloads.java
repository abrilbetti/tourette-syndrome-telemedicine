package org.tourette.common.protocol;

import org.tourette.common.exceptions.InvalidMessageException;
import org.tourette.common.model.Patient;
import org.tourette.common.model.enums.AccountStatus;
import org.tourette.common.model.Doctor;
import org.tourette.common.model.enums.DoctorSpecialty;
import org.tourette.common.model.enums.Gender;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * Converts the shared model objects into protocol fields and back
 * <p>
 * The server uses the "toFields" methods to write an answer and the client uses the
 * "fromFields" methods to read it.
 * Because both sides call THIS class, the order of the fields is written in one single place and can never get out of sync.
 * <p>
 * Empty text means "no value" (for example, a patient without phone number).
 */
public final class Payloads {

    /** Number of fields used by one doctor: id;name;surname;email;specialty;gender */
    public static final int DOCTOR_FIELD_COUNT = 6;

    /** Number of fields used by one patient profile: id;name;surname;gender;email;phone;dateOfBirth;assignedDoctorId */
    public static final int PATIENT_PROFILE_FIELD_COUNT = 8;

    private Payloads() {
        // Utility class so only static methods
    }

    //Doctor

    /** @return id;name;surname;email;specialty;gender */
    public static String[] doctorToFields(Doctor doctor) {
        return new String[]{
                String.valueOf(doctor.getDoctorID()),
                doctor.getName(),
                doctor.getSurname(),
                doctor.getEmail(),
                doctor.getDoctorSpecialty().name(),
                doctor.getGender().name()};
    }

    /**
     * Reads one doctor starting at field {@code first} of the message.
     * Only approved doctors travel through the network, so the status is APPROVED.
     *
     * @throws InvalidMessageException if a field is missing or has a wrong value
     */
    public static Doctor doctorFromFields(Message message, int first) throws InvalidMessageException {
        return new Doctor(
                message.getIntField(first),
                message.getField(first + 1),
                message.getField(first + 2),
                message.getField(first + 3),
                parseEnum(DoctorSpecialty.class, message.getField(first + 4)),
                parseEnum(Gender.class, message.getField(first + 5)),
                AccountStatus.APPROVED);
    }

    /** Joins several doctors one after the other: 6 fields each. */
    public static String[] doctorListToFields(List<Doctor> doctors) {
        List<String> fields = new ArrayList<>();
        for (Doctor doctor : doctors) {
            fields.addAll(List.of(doctorToFields(doctor)));
        }
        return fields.toArray(new String[0]);
    }

    /**
     * Reads every doctor of a LIST_DOCTORS answer.
     * @throws InvalidMessageException if the number of fields is not a multiple of 6 or a field is wrong
     */
    public static List<Doctor> doctorListFromFields(Message message) throws InvalidMessageException {
        if (message.getFieldCount() % DOCTOR_FIELD_COUNT != 0) {
            throw new InvalidMessageException("A doctor list needs " + DOCTOR_FIELD_COUNT
                    + " fields per doctor, but " + message.getFieldCount() + " fields were received");
        }
        List<Doctor> doctors = new ArrayList<>();
        for (int first = 0; first < message.getFieldCount(); first += DOCTOR_FIELD_COUNT) {
            doctors.add(doctorFromFields(message, first));
        }
        return doctors;
    }

    //Patient profile

    /** @return id;name;surname;gender;email;phone;dateOfBirth;assignedDoctorId */
    public static String[] patientProfileToFields(Patient patient) {
        return new String[]{
                String.valueOf(patient.getPatientID()),
                patient.getName(),
                patient.getSurname(),
                patient.getGender().name(),
                patient.getEmail(),
                patient.getPhoneNumber() == null ? "" : patient.getPhoneNumber(),
                patient.getDateOfBirth() == null ? "" : patient.getDateOfBirth().toString(),
              //  patient.getAssignedDoctorID()
        };
    }

    /** @throws InvalidMessageException if a field is missing or has a wrong value */
    public static Patient patientProfileFromFields(Message message) throws InvalidMessageException {
        String phone = message.getField(5);
        String dateOfBirth = message.getField(6);
        String doctorId = message.getField(7);
        try {
            //return new Patient(
                   /* message.getIntField(0),
                    message.getField(1),
                    message.getField(2),
                    String.valueOf(parseEnum(Gender.class, message.getField(3))),
                    message.getField(4),
                    phone.isEmpty() ? null : phone,
                    dateOfBirth.isEmpty() ? null : LocalDate.parse(dateOfBirth),
                    doctorId.isEmpty() ? null : message.getIntField(7)
                    */
            //);
            return null;
        } catch (DateTimeParseException e) {
            throw new InvalidMessageException("Wrong date of birth received: " + dateOfBirth, e);
        }
    }

    /**
     * Generic method to parse an enum from a string.
     * @param type  the enum class
     * @param text  the string to parse
     * @return
     * @param <E>  the enum type
     * @throws InvalidMessageException if the string does not match any enum constant
     */
    private static <E extends Enum<E>> E parseEnum(Class<E> type, String text) throws InvalidMessageException {
        try {
            return Enum.valueOf(type, text);
        } catch (IllegalArgumentException e) {
            throw new InvalidMessageException("Unknown " + type.getSimpleName() + " received: " + text, e);
        }
    }
}
