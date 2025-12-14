package sujan.mcp.core.metadata;

import lombok.Data;
import org.jspecify.annotations.NonNull;

/**
 * Represents a typed metadata value.
 * Currently supports STRING type with extensibility for future types.
 */
@Data
public class MetadataValue {
    /** The type of this metadata value */
    @NonNull
    MetadataValueType type;
    /** The string representation of the value */
    @NonNull
    String stringValue;

    /**
     * Constructs a new metadata value.
     * @param type the type of the value
     * @param stringValue the string representation
     */
    public MetadataValue(@NonNull MetadataValueType type, @NonNull String stringValue) {
        this.type = type;
        this.stringValue = stringValue;
    }
}
