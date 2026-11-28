package patient.infrastructure.protocol;

/**
 * This enum defines and categorizes possible protocol errors.
 */
public enum PatientProtocolErrorTypes {
    MALFORMED_JSON("The received JSON is malformed"),
    NULL_RESPONSE("The server response cannot be null"),
    INVALID_COMMON_FIELD("Missing or invalid common response field"),
    UNEXPECTED_FIELD("Unexpected response field"),
    INVALID_RESPONSE_TYPE("Invalid response type"),
    UNEXPECTED_ACTION("Unexpected response action"),
    INVALID_RESPONSE_STATUS("Invalid response status"),
    MISSING_DATA("The response does not contain the required data"),
    INVALID_DATA_STRUCTURE("Invalid response data structure"),
    INVALID_INFO_FIELD("The info field must contain a string"),
    INVALID_INTEGER_FIELD("Missing or invalid integer field"),
    INVALID_STRING_FIELD("Missing or invalid string field"),
    INVALID_BOOLEAN_FIELD("Missing or invalid boolean field"),
    INVALID_FIELD_VALUE("Invalid response field value"),
    INVALID_DATE_FORMAT("Invalid date or timestamp format");

    private final String message;

    PatientProtocolErrorTypes(String message){
        this.message = message;
    }


    public String getMessage(){
        return message;
    }

}
