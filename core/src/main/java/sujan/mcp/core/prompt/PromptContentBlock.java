package sujan.mcp.core.prompt;

import lombok.AccessLevel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import sujan.mcp.core.metadata.Metadata;
import sujan.mcp.core.metadata.MetadataAware;

import java.util.HashMap;
import java.util.Map;

@Data
public abstract class PromptContentBlock implements MetadataAware {
    @NonNull
    private final PromptContentType type;

    @Nullable
    private Metadata metadata;


    @Getter(value = AccessLevel.NONE)
    @Setter(value = AccessLevel.NONE)
    @EqualsAndHashCode.Exclude
    @ToString.Exclude
    private Map<String, String> attributes = new HashMap<>();

    public PromptContentBlock(@NonNull PromptContentType type) {
        this.type = type;
    }

    protected void putAttribute(@NonNull String key, @NonNull String value) {
        attributes.put(key, value);
    }

    protected String getAttribute(@NonNull String key) {
        return attributes.get(key);
    }
}
