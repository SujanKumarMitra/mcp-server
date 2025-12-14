package sujan.mcp.core;

public abstract class McpException extends RuntimeException {
    public McpException(String message) {
        super(message);
    }
    
    public McpException(String message, Throwable cause) {
        super(message, cause);
    }
}
