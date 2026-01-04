package sujan.mcp.core.prompt;

import lombok.ToString;
import org.jspecify.annotations.NonNull;
import sujan.mcp.core.constants.PromptConstants;

/**
 * Embedded binary resource content block.
 * Contains both the base64-encoded blob data and the resource URI it represents.
 */
@ToString(callSuper = true)
public class EmbeddedBlobResourceContent extends EmbeddedResourcePromptContent {
    /**
     * Constructs a new embedded blob resource content block.
     * @param blob the base64-encoded blob data
     * @param uri the resource URI
     */
    public EmbeddedBlobResourceContent(@NonNull String blob, @NonNull String uri) {
        super(PromptContentType.EMBEDDED_RESOURCE_BLOB, uri);
        putAttribute(PromptConstants.PROMPT_CONTENT_FIELD_BLOB, blob);
    }

    /**
     * Returns the base64-encoded blob data.
     * @return the blob data
     */
    @NonNull
    public String getBlob() {
        return getAttribute(PromptConstants.PROMPT_CONTENT_FIELD_BLOB);
    }

}
