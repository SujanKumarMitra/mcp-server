package sujan.mcp.core.prompt;

import lombok.ToString;
import org.jspecify.annotations.NonNull;
import sujan.mcp.core.constants.PromptConstants;

/**
 * Text content block for prompt messages.
 */
@ToString(callSuper = true)
public class TextPromptContent extends PromptContentBlock {
    /**
     * Constructs a new text content block.
     * @param text the text content
     */
    public TextPromptContent(@NonNull String text) {
        super(PromptContentType.TEXT);
        putAttribute(PromptConstants.PROMPT_CONTENT_FIELD_TEXT, text);
    }

    /**
     * Returns the text content.
     * @return the text
     */
    @NonNull
    public String getText() {
        return getAttribute(PromptConstants.PROMPT_CONTENT_FIELD_TEXT);
    }
}
