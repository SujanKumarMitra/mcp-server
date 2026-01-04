package sujan.mcp.core.prompt;

import lombok.ToString;
import org.jspecify.annotations.NonNull;
import sujan.mcp.core.constants.PromptConstants;

/**
 * Embedded text resource content block.
 * Contains both the text content and the resource URI it represents.
 */
@ToString(callSuper = true)
public class EmbeddedTextResourceContent extends EmbeddedResourcePromptContent {
    /**
     * Constructs a new embedded text resource content block.
     * @param text the text content
     * @param uri the resource URI
     */
    public EmbeddedTextResourceContent(@NonNull String text, @NonNull String uri) {
        super(PromptContentType.EMBEDDED_RESOURCE_TEXT, uri);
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
