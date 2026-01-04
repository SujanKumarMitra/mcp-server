package sujan.mcp.core.resource;

import sujan.mcp.core.McpException;

/**
 * Exception thrown when a requested resource is not found.
 */
public class ResourceNotFoundException extends McpException {
    /**
     * Constructs a new ResourceNotFoundException with the specified message.
     * @param message the error message
     */
    public ResourceNotFoundException(String message) {
        super(message);
    }

    /**
     * Constructs a new ResourceNotFoundException with the specified message and cause.
     * @param message the error message
     * @param cause the underlying cause
     */
    public ResourceNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
