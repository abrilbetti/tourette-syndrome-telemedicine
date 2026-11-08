package org.tourette.common.exceptions;

/**
 * Thrown when a value typed by the user is not valid: empty required field,
 * letters where a number is expected, or a number out of its allowed range.
 * It remembers which field failed, so the GUI or console can ask for that field again.
 */
public class InvalidInputException extends TelemedicineException {

    private static final long serialVersionUID = 1L;

    /** Name of the field that failed */
    private final String fieldName;

    /**
     * @param fieldName name of the field that failed, for example: "ticSeverity"
     * @param message   what is wrong with it, for example: "must be between 1 and 5"
     */
    public InvalidInputException(String fieldName, String message) {
        super(fieldName + ": " + message);
        this.fieldName = fieldName;
    }

    public String getFieldName() {
        return fieldName;
    }
}