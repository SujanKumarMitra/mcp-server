package sujan.mcp.core.constants;

public final class PaginationConstants {
    
    // Token version and prefix
    public static final String VERSION_PREFIX = "v1.0:";
    
    // System field keys
    public static final String SYSTEM_FIELD_EXPIRES_AT = "exp";
    
    // Token structure keys
    public static final String SYSTEM_KEY = "sys";
    public static final String DATA_KEY = "data";
    
    // Default TTL
    public static final long DEFAULT_TTL_HOURS = 24;
    
    // Expiry sentinel value
    public static final long EXPIRY_NOT_SET = -1;
    
    private PaginationConstants() {
        // Utility class - prevent instantiation
    }
}
