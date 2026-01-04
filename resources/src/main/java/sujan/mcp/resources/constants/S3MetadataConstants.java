package sujan.mcp.resources.constants;

/**
 * Constants for S3 object custom metadata keys used by MCP resources.
 */
public final class S3MetadataConstants {
    public static final String NAME = "x-mcp-name";
    public static final String TITLE = "x-mcp-title";
    public static final String DESCRIPTION = "x-mcp-description";
    public static final String MIME_TYPE = "x-mcp-mime-type";
    public static final String CONTENT_TYPE = "x-mcp-content-type";

    private S3MetadataConstants() {
        // Utility class
    }
}
