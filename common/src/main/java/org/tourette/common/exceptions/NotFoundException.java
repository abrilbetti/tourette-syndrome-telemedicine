package org.tourette.common.exceptions;

/**
 * Thrown when something requested by id does not exist: a patient, a doctor,
 * a symptom report or a recording. Generic exception
 */
public class NotFoundException extends TelemedicineException {

    private static final long serialVersionUID = 1L;

    /**
     * @param what type of thing that was searched, for example: "Patient"
     * @param id   the id that was not found
     */
    public NotFoundException(String what, int id) {
        super(what + " with id " + id + " not found");
    }
    /**
     * @param message full description, for example: "You have not chosen a doctor yet"
     */
    public NotFoundException(String message) {
        super(message);
    }
}
