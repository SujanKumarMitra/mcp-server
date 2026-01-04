package sujan.mcp.core.resource;

import lombok.Data;
import lombok.ToString;
import org.jspecify.annotations.NonNull;
import sujan.mcp.core.constants.ResourceConstants;

/**
 * Text resource content - plain text data.
 */
@Data
@ToString(callSuper = true)
public class TextResourceContents extends ResourceContents {
    /**
     * Constructs a new text resource content.
     * @param uri the resource URI
     * @param text the text content
     */
    public TextResourceContents(@NonNull String uri, @NonNull String text) {
        super(ResourceContentType.TEXT, uri);
        putAttribute(ResourceConstants.RESOURCE_CONTENT_FIELD_TEXT, text);
    }

    /**
     * Returns the text content.
     * @return the text
     */
    @NonNull
    public String getText() {
        return getAttribute(ResourceConstants.RESOURCE_CONTENT_FIELD_TEXT);
    }
}
