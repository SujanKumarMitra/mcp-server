package sujan.mcp.core;

/**
 * Exception thrown when backend operations fail (e.g., database, storage).
 * Indicates infrastructure-level errors rather than business logic violations.
 */
public class BackendException extends McpException {
    /**
     * Constructs a new backend exception with the specified message.
     * @param message the detail message
     */
    public BackendException(String message) {
        super(message);
    }

    /**
     * Constructs a new backend exception with the specified message and cause.
     * @param message the detail message
     * @param cause the underlying cause
     */
    public BackendException(String message, Throwable cause) {
        super(message, cause);
    }
}
