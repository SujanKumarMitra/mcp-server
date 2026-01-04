package sujan.mcp.core.prompt;

import lombok.ToString;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import sujan.mcp.core.constants.PromptConstants;

/**
 * Abstract base class for embedded resource content blocks.
 * Embedded resources include both the resource URI and the actual content data.
 */
@ToString(callSuper = true)
public abstract class EmbeddedResourcePromptContent extends PromptContentBlock {
    /**
     * Constructs a new embedded resource content block.
     * @param type the specific embedded resource type
     * @param uri the resource URI
     */
    public EmbeddedResourcePromptContent(@NonNull PromptContentType type, @NonNull String uri) {
        super(type);
        putAttribute(PromptConstants.PROMPT_CONTENT_FIELD_URI, uri);
    }

    /**
     * Returns the resource URI.
     * @return the URI
     */
    @NonNull
    public String getUri() {
        return getAttribute(PromptConstants.PROMPT_CONTENT_FIELD_URI);
    }

    /**
     * Returns the MIME type of the embedded resource.
     * @return the MIME type, or null if not set
     */
    @Nullable
    public String getMimeType() {
        return getAttribute(PromptConstants.PROMPT_CONTENT_FIELD_MIME_TYPE);
    }

    /**
     * Sets the MIME type of the embedded resource.
     * @param mimeType the MIME type
     */
    public void setMimeType(@NonNull String mimeType) {
        putAttribute(PromptConstants.PROMPT_CONTENT_FIELD_MIME_TYPE, mimeType);
    }
}
