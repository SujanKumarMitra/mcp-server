package sujan.mcp.core.pagination;

import sujan.mcp.core.McpException;

/**
 * Base exception for pagination-related errors.
 * Thrown when pagination tokens are invalid, expired, or unsupported.
 */
public class McpPaginationException extends McpException {
    /**
     * Constructs a new pagination exception with the specified message.
     * @param message the detail message
     */
    public McpPaginationException(String message) {
        super(message);
    }
    
    /**
     * Constructs a new pagination exception with the specified message and cause.
     * @param message the detail message
     * @param cause the underlying cause
     */
    public McpPaginationException(String message, Throwable cause) {
        super(message, cause);
    }
}
