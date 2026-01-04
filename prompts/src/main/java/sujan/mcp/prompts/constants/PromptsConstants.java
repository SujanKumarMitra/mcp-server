package sujan.mcp.prompts.constants;

/**
 * Constants for DynamoDB schema and message structure in the prompts implementation.
 * Defines attribute names for storing and retrieving prompt data from AWS services.
 */
public final class PromptsConstants {
    
    // DynamoDB attribute names
    /** DynamoDB attribute for prompt name (primary key) */
    public static final String DDB_ATTR_NAME = "name";
    /** DynamoDB attribute for prompt title */
    public static final String DDB_ATTR_TITLE = "title";
    /** DynamoDB attribute for prompt description */
    public static final String DDB_ATTR_DESCRIPTION = "description";
    /** DynamoDB attribute for prompt arguments list */
    public static final String DDB_ATTR_ARGUMENTS = "arguments";
    /** DynamoDB attribute for prompt metadata */
    public static final String DDB_ATTR_METADATA = "metadata";
    /** DynamoDB attribute for prompt messages array */
    public static final String DDB_ATTR_MESSAGES = "messages";
    
    // DynamoDB argument attribute names
    /** Argument field for name */
    public static final String DDB_ARG_NAME = "name";
    /** Argument field for title */
    public static final String DDB_ARG_TITLE = "title";
    /** Argument field for description */
    public static final String DDB_ARG_DESCRIPTION = "description";
    /** Argument field for required flag */
    public static final String DDB_ARG_REQUIRED = "required";
    
    // Pagination token data keys
    /** Token data key for last evaluated key in pagination */
    public static final String TOKEN_DATA_LAST = "last";
    
    // Message fields
    /** Message field for role (USER/ASSISTANT) */
    public static final String MESSAGE_FIELD_ROLE = "role";
    /** Message field for content type */
    public static final String MESSAGE_FIELD_CONTENT_TYPE = "contentType";
    /** Message field for S3 URI pointing to content */
    public static final String MESSAGE_FIELD_S3_URI = "s3URI";
    
    // Content type values
    /** Content type value for text content */
    public static final String CONTENT_TYPE_TEXT = "text";
    /** Content type value for image content */
    public static final String CONTENT_TYPE_IMAGE = "image";
    /** Content type value for audio content */
    public static final String CONTENT_TYPE_AUDIO = "audio";
    
    private PromptsConstants() {
        // Utility class - prevent instantiation
    }
}
