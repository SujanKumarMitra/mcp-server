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

/**
 * Abstract base class for all prompt content types.
 * Uses an internal attributes map for type-specific fields, with subclasses providing type-safe accessors.
 * Supports optional metadata attachment.
 */
@Data
public abstract class PromptContentBlock implements MetadataAware {
    /** The type of this content block */
    @NonNull
    private final PromptContentType type;

    /** Optional metadata for this content block */
    @Nullable
    private Metadata metadata;

    /** Internal storage for type-specific attributes (excluded from equals/hashCode/toString) */
    @Getter(value = AccessLevel.NONE)
    @Setter(value = AccessLevel.NONE)
    @EqualsAndHashCode.Exclude
    @ToString.Exclude
    private Map<String, String> attributes = new HashMap<>();

    /**
     * Constructs a new content block with the specified type.
     * @param type the content type
     */
    public PromptContentBlock(@NonNull PromptContentType type) {
        this.type = type;
    }

    /**
     * Stores a type-specific attribute (for use by subclasses).
     * @param key the attribute key
     * @param value the attribute value
     */
    protected void putAttribute(@NonNull String key, @NonNull String value) {
        attributes.put(key, value);
    }

    /**
     * Retrieves a type-specific attribute (for use by subclasses).
     * @param key the attribute key
     * @return the attribute value, or null if not present
     */
    protected String getAttribute(@NonNull String key) {
        return attributes.get(key);
    }
}
