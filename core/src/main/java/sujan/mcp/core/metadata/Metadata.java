package sujan.mcp.core.metadata;

import lombok.Data;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Container for custom metadata as key-value pairs.
 * Allows attaching arbitrary metadata to prompts, responses, and content blocks.
 */
@Data
public class Metadata {

    private final Map<String, MetadataValue> metadataMap;

    /**
     * Constructs a new empty metadata container.
     */
    public Metadata() {
        this.metadataMap = new HashMap<>();
    }

    /**
     * Stores a metadata value with the specified key.
     * @param key the metadata key
     * @param value the metadata value
     */
    public void put(@NonNull String key, @NonNull MetadataValue value) {
        this.metadataMap.put(key, value);
    }

    /**
     * Retrieves the metadata value for the specified key.
     * @param key the metadata key
     * @return the metadata value, or null if not present
     */
    public @Nullable MetadataValue get(@NonNull String key) {
        return this.metadataMap.get(key);
    }

    /**
     * Returns all keys in this metadata container.
     * @return set of all metadata keys
     */
    @NonNull
    public Set<String> keys() {
        return Collections.unmodifiableSet(this.metadataMap.keySet());
    }
}
