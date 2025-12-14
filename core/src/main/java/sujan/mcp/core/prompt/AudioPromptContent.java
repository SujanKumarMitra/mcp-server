package sujan.mcp.core.prompt;

import org.jspecify.annotations.NonNull;
import sujan.mcp.core.constants.PromptConstants;

public class AudioPromptContent extends PromptContentBlock {
    public AudioPromptContent(@NonNull String data, @NonNull String mimeType) {
        super(PromptContentType.AUDIO);
        putAttribute(PromptConstants.PROMPT_CONTENT_FIELD_DATA, data);
        putAttribute(PromptConstants.PROMPT_CONTENT_FIELD_MIME_TYPE, mimeType);
    }

    @NonNull
    public String getData() {
        return getAttribute(PromptConstants.PROMPT_CONTENT_FIELD_DATA);
    }

    @NonNull
    public String getMimeType() {
        return getAttribute(PromptConstants.PROMPT_CONTENT_FIELD_MIME_TYPE);
    }
}
