package sujan.mcp.core.resource;

import lombok.AccessLevel;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import org.jspecify.annotations.NonNull;
import sujan.mcp.core.constants.ResourceConstants;

import java.util.HashMap;
import java.util.Map;

/**
 * Abstract base class for all resource content types.
 * Uses an internal attributes map for type-specific fields, with subclasses providing type-safe accessors.
 */
@Data
public abstract class ResourceContents {
    /**
     * The type of this content
     */
    @NonNull
    private final ResourceContentType type;

    /**
     * The URI of the resource
     */
    @NonNull
    private final String uri;

    /**
     * Internal storage for type-specific attributes (excluded from equals/hashCode/toString)
     */
    @Getter(value = AccessLevel.NONE)
    @Setter(value = AccessLevel.NONE)
    private Map<String, String> attributes = new HashMap<>();

    /**
     * Constructs a new resource content with the specified type and URI.
     * @param type the content type
     * @param uri the resource URI
     */
    public ResourceContents(@NonNull ResourceContentType type, @NonNull String uri) {
        this.type = type;
        this.uri = uri;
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

    /**
     * Sets the optional MIME type.
     * @param mimeType the MIME type
     */
    public void setMimeType(@NonNull String mimeType) {
        putAttribute(ResourceConstants.RESOURCE_CONTENT_FIELD_MIME_TYPE, mimeType);
    }

    /**
     * Returns the optional MIME type.
     * @return the MIME type, or null if not set
     */
    public String getMimeType() {
        return getAttribute(ResourceConstants.RESOURCE_CONTENT_FIELD_MIME_TYPE);
    }
}
