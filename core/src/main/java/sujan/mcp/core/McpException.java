package sujan.mcp.core;

/**
 * Base exception for all MCP-related errors.
 * All domain-specific exceptions should extend this class to maintain a consistent exception hierarchy.
 */
public abstract class McpException extends RuntimeException {
    /**
     * Constructs a new MCP exception with the specified message.
     * @param message the detail message
     */
    public McpException(String message) {
        super(message);
    }
    
    /**
     * Constructs a new MCP exception with the specified message and cause.
     * @param message the detail message
     * @param cause the cause of this exception
     */
    public McpException(String message, Throwable cause) {
        super(message, cause);
    }
}
