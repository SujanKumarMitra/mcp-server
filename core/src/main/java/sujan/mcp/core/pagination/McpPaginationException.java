package sujan.mcp.core.pagination;

import sujan.mcp.core.McpException;

public class McpPaginationException extends McpException {
    public McpPaginationException(String message) {
        super(message);
    }
    
    public McpPaginationException(String message, Throwable cause) {
        super(message, cause);
    }
}
