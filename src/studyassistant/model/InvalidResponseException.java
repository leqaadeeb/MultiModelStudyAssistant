package studyassistant.model;

/** Signals that a provider replied, but its payload did not contain a usable answer. */
public class InvalidResponseException extends IllegalStateException {
    public InvalidResponseException(String message) {
        super(message);
    }

    public InvalidResponseException(String message, Throwable cause) {
        super(message, cause);
    }
}
