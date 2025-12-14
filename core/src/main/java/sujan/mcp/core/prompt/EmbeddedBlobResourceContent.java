package sujan.mcp.core.prompt;

import org.jspecify.annotations.NonNull;
import sujan.mcp.core.constants.PromptConstants;

public class EmbeddedBlobResourceContent extends EmbeddedResourcePromptContent {
    public EmbeddedBlobResourceContent(@NonNull String blob, @NonNull String uri) {
        super(PromptContentType.EMBEDDED_RESOURCE_BLOB, uri);
        putAttribute(PromptConstants.PROMPT_CONTENT_FIELD_BLOB, blob);
    }

    @NonNull
    public String getBlob() {
        return getAttribute(PromptConstants.PROMPT_CONTENT_FIELD_BLOB);
    }

}
