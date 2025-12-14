package sujan.mcp.core.prompt;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import sujan.mcp.core.BadDataException;
import sujan.mcp.core.constants.PromptConstants;

/**
 * Content block referencing an external resource by URI.
 * Includes optional metadata like title, description, and size.
 */
public class ResourceLinkPromptContent extends PromptContentBlock {

    /**
     * Constructs a new resource link content block.
     * @param name the resource name
     * @param uri the resource URI
     */
    public ResourceLinkPromptContent(@NonNull String name, @NonNull String uri) {
        super(PromptContentType.RESOURCE_LINK);
        putAttribute(PromptConstants.PROMPT_CONTENT_FIELD_NAME, name);
        putAttribute(PromptConstants.PROMPT_CONTENT_FIELD_URI, uri);
    }

    /**
     * Returns the resource name.
     * @return the name
     */
    @NonNull
    public String getName() {
        return getAttribute(PromptConstants.PROMPT_CONTENT_FIELD_NAME);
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
     * Returns the resource description.
     * @return the description, or null if not set
     */
    @Nullable
    public String getDescription() {
        return getAttribute(PromptConstants.PROMPT_CONTENT_FIELD_DESCRIPTION);
    }

    /**
     * Sets the resource description.
     * @param description the description
     */
    public void setDescription(@NonNull String description) {
        putAttribute(PromptConstants.PROMPT_CONTENT_FIELD_DESCRIPTION, description);
    }

    /**
     * Returns the resource title.
     * @return the title, or null if not set
     */
    @Nullable
    public String getTitle() {
        return getAttribute(PromptConstants.PROMPT_CONTENT_FIELD_TITLE);
    }

    /**
     * Sets the resource title.
     * @param title the title
     */
    public void setTitle(@NonNull String title) {
        putAttribute(PromptConstants.PROMPT_CONTENT_FIELD_DESCRIPTION, title);
    }

    /**
     * Sets the resource size in bytes.
     * @param size the size in bytes
     */
    public void setSize(long size) {
        putAttribute(PromptConstants.PROMPT_CONTENT_FIELD_SIZE, Long.toString(size));
    }

    /**
     * Returns the resource size in bytes.
     * @return the size
     * @throws BadDataException if the size value cannot be parsed
     */
    public long getSize() {
        String size = getAttribute(PromptConstants.PROMPT_CONTENT_FIELD_SIZE);
        try {
            return Long.parseLong(size);
        } catch (NumberFormatException e) {
            throw new BadDataException("Couldn't parse size of prompt content with size <" + size + ">", e);
        }
    }

}
