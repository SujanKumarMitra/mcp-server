package sujan.mcp.core.metadata;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MetadataTest {

    private Metadata metadata;
    private MetadataValue testValue;

    @BeforeEach
    void setUp() {
        metadata = new Metadata();
        testValue = new MetadataValue(MetadataValueType.STRING, "test-value");
    }

    @Test
    void put_storesValue() {
        // When
        metadata.put("key1", testValue);
        
        // Then
        assertEquals(testValue, metadata.get("key1"));
    }

    @Test
    void get_returnsNullForNonExistentKey() {
        // When/Then
        assertNull(metadata.get("non-existent"));
    }

    @Test
    void put_overwritesExistingValue() {
        // Given
        MetadataValue newValue = new MetadataValue(MetadataValueType.STRING, "new-value");
        
        // When
        metadata.put("key1", testValue);
        metadata.put("key1", newValue);
        
        // Then
        assertEquals(newValue, metadata.get("key1"));
        assertEquals("new-value", metadata.get("key1").getStringValue());
    }
}
