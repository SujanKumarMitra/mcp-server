package sujan.mcp.core.prompt;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import sujan.mcp.core.BadDataException;
import sujan.mcp.core.constants.PromptConstants;

public class ResourceLinkPromptContent extends PromptContentBlock {

    public ResourceLinkPromptContent(@NonNull String name, @NonNull String uri) {
        super(PromptContentType.RESOURCE_LINK);
        putAttribute(PromptConstants.PROMPT_CONTENT_FIELD_NAME, name);
        putAttribute(PromptConstants.PROMPT_CONTENT_FIELD_URI, uri);
    }

    @NonNull
    public String getName() {
        return getAttribute(PromptConstants.PROMPT_CONTENT_FIELD_NAME);
    }

    @NonNull
    public String getUri() {
        return getAttribute(PromptConstants.PROMPT_CONTENT_FIELD_URI);
    }

    @Nullable
    public String getDescription() {
        return getAttribute(PromptConstants.PROMPT_CONTENT_FIELD_DESCRIPTION);
    }

    public void setDescription(@NonNull String description) {
        putAttribute(PromptConstants.PROMPT_CONTENT_FIELD_DESCRIPTION, description);
    }

    @Nullable
    public String getTitle() {
        return getAttribute(PromptConstants.PROMPT_CONTENT_FIELD_TITLE);
    }

    public void setTitle(@NonNull String title) {
        putAttribute(PromptConstants.PROMPT_CONTENT_FIELD_DESCRIPTION, title);
    }

    public void setSize(long size) {
        putAttribute(PromptConstants.PROMPT_CONTENT_FIELD_SIZE, Long.toString(size));
    }

    public long getSize() {
        String size = getAttribute(PromptConstants.PROMPT_CONTENT_FIELD_SIZE);
        try {
            return Long.parseLong(size);
        } catch (NumberFormatException e) {
            throw new BadDataException("Couldn't parse size of prompt content with size <" + size + ">", e);
        }
    }

}
