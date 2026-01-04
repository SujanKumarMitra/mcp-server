package sujan.mcp.core.constants;

/**
 * Constants for field names used in {@link sujan.mcp.core.resource.ResourceContents} implementations.
 * These constants ensure consistent attribute naming across all content types.
 */
public class ResourceConstants {

    // Text content fields
    /** Field name for text content */
    public static final String RESOURCE_CONTENT_FIELD_TEXT = "text";
    
    // Blob content fields
    /** Field name for base64-encoded blob data */
    public static final String RESOURCE_CONTENT_FIELD_BLOB = "blob";
    
    // Common fields
    /** Field name for MIME type */
    public static final String RESOURCE_CONTENT_FIELD_MIME_TYPE = "mimeType";

    private ResourceConstants() {
        // Utility class - prevent instantiation
    }
}
