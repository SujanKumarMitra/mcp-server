package sujan.mcp.core.pagination;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import sujan.mcp.core.constants.PaginationConstants;

import java.time.Duration;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

public class PageToken {
    private final Map<String, String> system;
    private final Map<String, String> data;
    
    public PageToken() {
        this.system = new HashMap<>();
        this.data = new HashMap<>();
    }
    
    public void putData(@NonNull String key, @NonNull String value) {
        data.put(key, value);
    }
    
    @Nullable
    public String getData(@NonNull String key) {
        return data.get(key);
    }

    public Collection<String> getDataKeys() {
        return data.keySet();
    }
    
    @NonNull
    public Map<String, String> getAllData() {
        return new HashMap<>(data);
    }
    
    @NonNull
    public Map<String, String> getSystemFields() {
        return new HashMap<>(system);
    }
    
    public void setExpiry(@NonNull Duration duration) {
        system.put(PaginationConstants.SYSTEM_FIELD_EXPIRES_AT, String.valueOf(System.currentTimeMillis() + duration.toMillis()));
    }
    
    public void setExpiryAt(long expiryAtMillis) {
        system.put(PaginationConstants.SYSTEM_FIELD_EXPIRES_AT, String.valueOf(expiryAtMillis));
    }
    
    public long getExpiryAt() {
        String expiryStr = system.get(PaginationConstants.SYSTEM_FIELD_EXPIRES_AT);
        return expiryStr != null ? Long.parseLong(expiryStr) : PaginationConstants.EXPIRY_NOT_SET;
    }
    
    public boolean isExpired() {
        long expiryAt = getExpiryAt();
        return expiryAt != PaginationConstants.EXPIRY_NOT_SET && System.currentTimeMillis() > expiryAt;
    }
}
