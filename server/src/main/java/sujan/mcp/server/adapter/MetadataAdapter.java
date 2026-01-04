package sujan.mcp.server.adapter;

import sujan.mcp.core.metadata.Metadata;
import sujan.mcp.core.metadata.MetadataValue;

import java.util.HashMap;
import java.util.Map;

/**
 * Converts domain metadata to MCP-compatible map format.
 */
public final class MetadataAdapter {

    private MetadataAdapter() {}

    public static Map<String, Object> toMetaMap(Metadata metadata) {
        if (metadata == null) {
            return null;
        }
        Map<String, Object> map = new HashMap<>();
        for (String key : metadata.keys()) {
            MetadataValue value = metadata.get(key);
            map.put(key, switch (value.getType()) {
                case STRING -> value.getStringValue();
            });
        }
        return map.isEmpty() ? null : map;
    }
}
