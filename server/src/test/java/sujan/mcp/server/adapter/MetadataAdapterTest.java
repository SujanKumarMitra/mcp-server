package sujan.mcp.server.adapter;

import org.junit.jupiter.api.Test;
import sujan.mcp.core.metadata.Metadata;
import sujan.mcp.core.metadata.MetadataValue;
import sujan.mcp.core.metadata.MetadataValueType;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class MetadataAdapterTest {

    @Test
    void toMetaMap_returnsNullForNullMetadata() {
        assertNull(MetadataAdapter.toMetaMap(null));
    }

    @Test
    void toMetaMap_returnsNullForEmptyMetadata() {
        Metadata metadata = new Metadata();
        assertNull(MetadataAdapter.toMetaMap(metadata));
    }

    @Test
    void toMetaMap_convertsStringValues() {
        Metadata metadata = new Metadata();
        metadata.put("key1", new MetadataValue(MetadataValueType.STRING, "value1"));
        metadata.put("key2", new MetadataValue(MetadataValueType.STRING, "value2"));

        Map<String, Object> result = MetadataAdapter.toMetaMap(metadata);

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("value1", result.get("key1"));
        assertEquals("value2", result.get("key2"));
    }
}
