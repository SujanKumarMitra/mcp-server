package sujan.mcp.core.pagination;

/**
 * Exception thrown when a pagination token has expired.
 * Clients should restart pagination from the beginning when this occurs.
 */
public class TokenExpiredException extends McpPaginationException {
    /**
     * Constructs a new token expired exception with the specified message.
     * @param message the detail message including expiry timestamp
     */
    public TokenExpiredException(String message) {
        super(message);
    }
}
