package sujan.mcp.core.metadata;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

public class Metadata {

    private final Map<String, MetadataValue> metadataMap;

    public Metadata() {
        this.metadataMap = new HashMap<>();
    }

    public void put(@NonNull String key, @NonNull MetadataValue value) {
        this.metadataMap.put(key, value);
    }

    public @Nullable MetadataValue get(@NonNull String key) {
        return this.metadataMap.get(key);
    }
}
