package sujan.mcp.core.metadata;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

/**
 * Container for custom metadata as key-value pairs.
 * Allows attaching arbitrary metadata to prompts, responses, and content blocks.
 */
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
}
