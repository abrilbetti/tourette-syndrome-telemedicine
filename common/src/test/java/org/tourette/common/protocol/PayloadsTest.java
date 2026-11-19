package org.tourette.common.protocol;

import org.junit.jupiter.api.Test;
import org.tourette.common.exceptions.InvalidMessageException;
import org.tourette.common.model.enums.AccountStatus;
import org.tourette.common.model.Doctor;
import org.tourette.common.model.enums.DoctorSpecialty;
import org.tourette.common.model.enums.Gender;
import org.tourette.common.model.PatientProfile;
import java.time.LocalDate;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Checks that what the server writes with Payloads is read back identically by the client,
 * including through a real protocol line (escaping). Never delete tests.
 */
class PayloadsTest {

    private static final Doctor MARTA = new Doctor(2, "Marta", "Lopez", "marta@example.com",
            DoctorSpecialty.NEUROLOGY, Gender.FEMALE, AccountStatus.APPROVED);

    /** Simulates the network: the server builds the line, the client parses it */
    private static Message sendThroughTheNetwork(String... fields) throws InvalidMessageException {
        return Message.parse(new Message(Command.OK, fields).toLine());
    }

    @Test
    void doctorSurvivesTheTrip() throws InvalidMessageException {
        Doctor received = Payloads.doctorFromFields(sendThroughTheNetwork(Payloads.doctorToFields(MARTA)), 0);

        assertEquals(2, received.getDoctorID());
        assertEquals("Marta", received.getName());
        assertEquals("Lopez", received.getSurname());
        assertEquals("marta@example.com", received.getEmail());
        assertEquals(DoctorSpecialty.NEUROLOGY, received.getDoctorSpecialty());
        assertEquals(Gender.FEMALE, received.getGender());
    }

    @Test
    void listOfDoctorsUsesSixFieldsEach() throws InvalidMessageException {
        Doctor juan = new Doctor(5, "Juan;Jose", "Ruiz", "juan@example.com",
                DoctorSpecialty.PSYCHIATRY, Gender.MALE, AccountStatus.APPROVED);

        String[] fields = Payloads.doctorListToFields(List.of(MARTA, juan));
        List<Doctor> received = Payloads.doctorListFromFields(sendThroughTheNetwork(fields));

        assertEquals(12, fields.length);
        assertEquals(2, received.size());
        assertEquals("Juan;Jose", received.get(1).getName()); // a ';' inside a name does not break the list
    }

    @Test
    void emptyDoctorListIsValid() throws InvalidMessageException {
        assertTrue(Payloads.doctorListFromFields(sendThroughTheNetwork()).isEmpty());
    }

    @Test
    void doctorListWithMissingFieldsIsRejected() {
        assertThrows(InvalidMessageException.class,
                () -> Payloads.doctorListFromFields(sendThroughTheNetwork("2", "Marta", "Lopez")));
    }

    @Test
    void completePatientProfileSurvivesTheTrip() throws InvalidMessageException {
        PatientProfile sent = new PatientProfile(1, "Ana", "Garcia", Gender.FEMALE, "ana@example.com",
                "600 123 456", LocalDate.of(2004, 3, 15), 2);

        PatientProfile received = Payloads.patientProfileFromFields(
                sendThroughTheNetwork(Payloads.patientProfileToFields(sent)));

        assertEquals(sent, received); // records compare all their fields
    }

    @Test
    void optionalPatientFieldsTravelAsEmptyText() throws InvalidMessageException {
        PatientProfile sent = new PatientProfile(3, "Luis", "Perez", Gender.MALE, "luis@example.com",
                null, null, PatientProfile.NO_DOCTOR);

        PatientProfile received = Payloads.patientProfileFromFields(
                sendThroughTheNetwork(Payloads.patientProfileToFields(sent)));

        assertNull(received.phone());
        assertNull(received.dateOfBirth());
        assertFalse(received.hasDoctor());
        assertEquals(sent, received);
    }
}
