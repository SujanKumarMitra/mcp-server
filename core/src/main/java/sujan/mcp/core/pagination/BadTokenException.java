package sujan.mcp.core.pagination;

/**
 * Exception thrown when a pagination token cannot be decoded or is malformed.
 * Indicates the token structure is invalid or corrupted.
 */
public class BadTokenException extends McpPaginationException {
    /**
     * Constructs a new bad token exception with the specified message.
     * @param message the detail message describing the token issue
     */
    public BadTokenException(String message) {
        super(message);
    }
}
