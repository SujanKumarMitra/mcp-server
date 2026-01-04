package sujan.mcp.resources.provider;

import sujan.mcp.core.McpException;

/**
 * Exception thrown when a resource URI has an unsupported or invalid scheme.
 */
public class InvalidResourceURISchemeException extends McpException {
    /**
     * Constructs a new InvalidResourceURISchemeException with the specified message.
     * @param message the error message
     */
    public InvalidResourceURISchemeException(String message) {
        super(message);
    }

    /**
     * Constructs a new InvalidResourceURISchemeException with the specified message and cause.
     * @param message the error message
     * @param cause the underlying cause
     */
    public InvalidResourceURISchemeException(String message, Throwable cause) {
        super(message, cause);
    }
}
