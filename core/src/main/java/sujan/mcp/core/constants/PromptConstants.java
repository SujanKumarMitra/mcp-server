package sujan.mcp.core.constants;

/**
 * Constants for field names used in {@link sujan.mcp.core.prompt.PromptContentBlock} implementations.
 * These constants ensure consistent attribute naming across all content types.
 */
public class PromptConstants {

    // Text content fields
    /** Field name for text content */
    public static final String PROMPT_CONTENT_FIELD_TEXT = "text";
    
    // Image content fields
    /** Field name for base64-encoded data (image/audio) */
    public static final String PROMPT_CONTENT_FIELD_DATA = "data";
    /** Field name for MIME type */
    public static final String PROMPT_CONTENT_FIELD_MIME_TYPE = "mimeType";
    
    // Resource link fields
    /** Field name for resource name */
    public static final String PROMPT_CONTENT_FIELD_NAME = "name";
    /** Field name for resource URI */
    public static final String PROMPT_CONTENT_FIELD_URI = "uri";
    /** Field name for resource description */
    public static final String PROMPT_CONTENT_FIELD_DESCRIPTION = "description";
    /** Field name for resource title */
    public static final String PROMPT_CONTENT_FIELD_TITLE = "title";
    /** Field name for resource size in bytes */
    public static final String PROMPT_CONTENT_FIELD_SIZE = "size";
    
    // Embedded resource fields
    /** Field name for embedded blob data */
    public static final String PROMPT_CONTENT_FIELD_BLOB = "blob";

    private PromptConstants() {
        // Utility class - prevent instantiation
    }
}
