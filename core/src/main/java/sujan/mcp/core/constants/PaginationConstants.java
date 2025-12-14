package sujan.mcp.core.constants;

/**
 * Constants for pagination token structure and encoding.
 * Defines the format and field names for {@link sujan.mcp.core.pagination.PageToken}.
 */
public final class PaginationConstants {
    
    // Token version and prefix
    /** Version prefix for encoded tokens (format: "v1.0:base64data") */
    public static final String VERSION_PREFIX = "v1.0:";
    
    // System field keys
    /** System field key for expiry timestamp in milliseconds */
    public static final String SYSTEM_FIELD_EXPIRES_AT = "exp";
    
    // Token structure keys
    /** JSON key for system fields in encoded token */
    public static final String SYSTEM_KEY = "sys";
    /** JSON key for data fields in encoded token */
    public static final String DATA_KEY = "data";
    
    // Default TTL
    /** Default time-to-live for tokens in hours */
    public static final long DEFAULT_TTL_HOURS = 24;
    
    // Expiry sentinel value
    /** Sentinel value indicating expiry is not set */
    public static final long EXPIRY_NOT_SET = -1;
    
    private PaginationConstants() {
        // Utility class - prevent instantiation
    }
}
