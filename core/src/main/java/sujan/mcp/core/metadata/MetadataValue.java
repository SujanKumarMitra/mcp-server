package sujan.mcp.core.metadata;

import lombok.Data;
import org.jspecify.annotations.NonNull;

@Data
public class MetadataValue {
    @NonNull
    MetadataValueType type;
    @NonNull
    String stringValue;

    public MetadataValue(@NonNull MetadataValueType type, @NonNull String stringValue) {
        this.type = type;
        this.stringValue = stringValue;
    }
}
