package sujan.mcp.core.pagination;

import lombok.AccessLevel;
import lombok.Data;
import lombok.Getter;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import sujan.mcp.core.constants.PaginationConstants;

import java.time.Duration;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

/**
 * Represents a pagination token with system fields and implementation-specific data.
 * Tokens are opaque to clients and encoded/decoded by {@link PageTokenCodec}.
 */
@Data
public class PageToken {
    @Getter(AccessLevel.NONE)
    private final Map<String, String> system;
    @Getter(AccessLevel.NONE)
    private final Map<String, String> data;
    
    /**
     * Constructs a new empty page token.
     */
    public PageToken() {
        this.system = new HashMap<>();
        this.data = new HashMap<>();
    }
    
    /**
     * Stores implementation-specific data in the token.
     * @param key the data key
     * @param value the data value
     */
    public void putData(@NonNull String key, @NonNull String value) {
        data.put(key, value);
    }
    
    /**
     * Retrieves implementation-specific data from the token.
     * @param key the data key
     * @return the data value, or null if not present
     */
    @Nullable
    public String getData(@NonNull String key) {
        return data.get(key);
    }

    /**
     * Returns all data keys in this token.
     * @return collection of data keys
     */
    public Collection<String> getDataKeys() {
        return data.keySet();
    }
    
    /**
     * Returns a copy of all data fields.
     * @return map of all data key-value pairs
     */
    @NonNull
    public Map<String, String> getAllData() {
        return new HashMap<>(data);
    }
    
    /**
     * Returns a copy of all system fields.
     * @return map of all system key-value pairs
     */
    @NonNull
    public Map<String, String> getSystemFields() {
        return new HashMap<>(system);
    }
    
    /**
     * Sets the token expiry relative to current time.
     * @param duration the time-to-live duration
     */
    public void setExpiry(@NonNull Duration duration) {
        system.put(PaginationConstants.SYSTEM_FIELD_EXPIRES_AT, String.valueOf(System.currentTimeMillis() + duration.toMillis()));
    }
    
    /**
     * Sets the token expiry to an absolute timestamp.
     * @param expiryAtMillis the expiry timestamp in milliseconds since epoch
     */
    public void setExpiryAt(long expiryAtMillis) {
        system.put(PaginationConstants.SYSTEM_FIELD_EXPIRES_AT, String.valueOf(expiryAtMillis));
    }
    
    /**
     * Returns the expiry timestamp of this token.
     * @return expiry timestamp in milliseconds, or {@link PaginationConstants#EXPIRY_NOT_SET} if not set
     */
    public long getExpiryAt() {
        String expiryStr = system.get(PaginationConstants.SYSTEM_FIELD_EXPIRES_AT);
        return expiryStr != null ? Long.parseLong(expiryStr) : PaginationConstants.EXPIRY_NOT_SET;
    }
    
    /**
     * Checks if this token has expired.
     * @return true if the token is past its expiry time, false otherwise
     */
    public boolean isExpired() {
        long expiryAt = getExpiryAt();
        return expiryAt != PaginationConstants.EXPIRY_NOT_SET && System.currentTimeMillis() > expiryAt;
    }
}
