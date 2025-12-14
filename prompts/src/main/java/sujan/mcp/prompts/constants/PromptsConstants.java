package sujan.mcp.prompts.constants;

public final class PromptsConstants {
    
    // DynamoDB attribute names
    public static final String DDB_ATTR_NAME = "name";
    public static final String DDB_ATTR_TITLE = "title";
    public static final String DDB_ATTR_DESCRIPTION = "description";
    public static final String DDB_ATTR_ARGUMENTS = "arguments";
    public static final String DDB_ATTR_METADATA = "metadata";
    public static final String DDB_ATTR_MESSAGES = "messages";
    
    // DynamoDB argument attribute names
    public static final String DDB_ARG_NAME = "name";
    public static final String DDB_ARG_TITLE = "title";
    public static final String DDB_ARG_DESCRIPTION = "description";
    public static final String DDB_ARG_REQUIRED = "required";
    
    // Pagination token data keys
    public static final String TOKEN_DATA_LAST = "last";
    
    // Message fields
    public static final String MESSAGE_FIELD_ROLE = "role";
    public static final String MESSAGE_FIELD_CONTENT_TYPE = "contentType";
    public static final String MESSAGE_FIELD_S3_URI = "s3URI";
    
    private PromptsConstants() {
        // Utility class - prevent instantiation
    }
}
