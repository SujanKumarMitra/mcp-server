package sujan.mcp.core.pagination;

public class TokenExpiredException extends McpPaginationException {
    public TokenExpiredException(String message) {
        super(message);
    }
}
