package sujan.mcp.core.pagination;

public class UnsupportedTokenVersionException extends McpPaginationException {
    public UnsupportedTokenVersionException(String version) {
        super("Unsupported token version: " + version);
    }
}
