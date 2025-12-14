package sujan.mcp.core.prompt;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import sujan.mcp.core.constants.PromptConstants;

public abstract class EmbeddedResourcePromptContent extends PromptContentBlock {
    public EmbeddedResourcePromptContent(@NonNull PromptContentType type, @NonNull String uri) {
        super(type);
        putAttribute(PromptConstants.PROMPT_CONTENT_FIELD_URI, uri);
    }

    @NonNull
    public String getUri() {
        return getAttribute(PromptConstants.PROMPT_CONTENT_FIELD_URI);
    }

    @Nullable
    public String getMimeType() {
        return getAttribute(PromptConstants.PROMPT_CONTENT_FIELD_MIME_TYPE);
    }

    public void setMimeType(@NonNull String mimeType) {
        putAttribute(PromptConstants.PROMPT_CONTENT_FIELD_MIME_TYPE, mimeType);
    }
}
