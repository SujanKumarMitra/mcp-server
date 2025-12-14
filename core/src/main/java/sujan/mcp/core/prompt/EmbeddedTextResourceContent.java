package sujan.mcp.core.prompt;

import org.jspecify.annotations.NonNull;
import sujan.mcp.core.constants.PromptConstants;

public class EmbeddedTextResourceContent extends EmbeddedResourcePromptContent {
    public EmbeddedTextResourceContent(@NonNull String text, @NonNull String uri) {
        super(PromptContentType.EMBEDDED_RESOURCE_TEXT, uri);
        putAttribute(PromptConstants.PROMPT_CONTENT_FIELD_TEXT, text);
    }

    @NonNull
    public String getText() {
        return getAttribute(PromptConstants.PROMPT_CONTENT_FIELD_TEXT);
    }

}
