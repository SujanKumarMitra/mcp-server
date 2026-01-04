package sujan.mcp.resources.constants;

/**
 * Constants for MCP resource operations.
 */
public final class ResourceConstants {
    // S3 metadata keys
    public static final String NAME = "mcp-name";
    public static final String TITLE = "mcp-title";
    public static final String DESCRIPTION = "mcp-description";
    public static final String MIME_TYPE = "mcp-mime-type";
    public static final String CONTENT_TYPE = "mcp-content-type";
    
    // Pagination
    public static final String CONTINUATION_TOKEN = "token";

    private ResourceConstants() {
        // Utility class
    }
}
