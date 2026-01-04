package sujan.mcp.resources.constants;

/**
 * Constants for MCP resource operations.
 */
public final class ResourceConstants {
    // S3 metadata keys
    public static final String NAME = "x-amzn-meta-mcp-name";
    public static final String TITLE = "x-amzn-meta-mcp-title";
    public static final String DESCRIPTION = "x-amzn-meta-mcp-description";
    public static final String MIME_TYPE = "x-amzn-meta-mcp-mime-type";
    public static final String CONTENT_TYPE = "x-amzn-meta-mcp-content-type";
    
    // Pagination
    public static final String CONTINUATION_TOKEN = "token";

    private ResourceConstants() {
        // Utility class
    }
}
