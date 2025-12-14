package sujan.mcp.core;

/**
 * Exception thrown when data retrieved from backend is malformed or invalid.
 * Indicates data integrity issues such as missing required fields or unparseable values.
 */
public class BadDataException extends BackendException {
    /**
     * Constructs a new bad data exception with the specified message.
     * @param message the detail message describing the data issue
     */
    public BadDataException(String message) {
        super(message);
    }

    /**
     * Constructs a new bad data exception with the specified message and cause.
     * @param message the detail message
     * @param cause the underlying parsing or validation error
     */
    public BadDataException(String message, Throwable cause) {
        super(message, cause);
    }
}
