package sujan.mcp.core.pagination;

/**
 * Exception thrown when a pagination token has an unsupported version prefix.
 * Indicates version mismatch between token encoder and decoder.
 */
public class UnsupportedTokenVersionException extends McpPaginationException {
    /**
     * Constructs a new unsupported token version exception.
     * @param version the unsupported version string found in the token
     */
    public UnsupportedTokenVersionException(String version) {
        super("Unsupported token version: " + version);
    }
}
