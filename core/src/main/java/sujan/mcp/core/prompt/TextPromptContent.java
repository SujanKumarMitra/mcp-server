package sujan.mcp.core.prompt;

import org.jspecify.annotations.NonNull;
import sujan.mcp.core.constants.PromptConstants;

public class TextPromptContent extends PromptContentBlock {
    public TextPromptContent(@NonNull String text) {
        super(PromptContentType.TEXT);
        putAttribute(PromptConstants.PROMPT_CONTENT_FIELD_TEXT, text);
    }

    @NonNull
    public String getText() {
        return getAttribute(PromptConstants.PROMPT_CONTENT_FIELD_TEXT);
    }
}
