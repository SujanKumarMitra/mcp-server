package sujan.mcp.core.prompt;

import lombok.ToString;
import org.jspecify.annotations.NonNull;
import sujan.mcp.core.constants.PromptConstants;

/**
 * Audio content block with base64-encoded data.
 * Supports standard audio MIME types (e.g., audio/mpeg, audio/wav).
 */
@ToString(callSuper = true)
public class AudioPromptContent extends PromptContentBlock {
    /**
     * Constructs a new audio content block.
     * @param data the base64-encoded audio data
     * @param mimeType the MIME type (e.g., "audio/mpeg")
     */
    public AudioPromptContent(@NonNull String data, @NonNull String mimeType) {
        super(PromptContentType.AUDIO);
        putAttribute(PromptConstants.PROMPT_CONTENT_FIELD_DATA, data);
        putAttribute(PromptConstants.PROMPT_CONTENT_FIELD_MIME_TYPE, mimeType);
    }

    /**
     * Returns the base64-encoded audio data.
     * @return the audio data
     */
    @NonNull
    public String getData() {
        return getAttribute(PromptConstants.PROMPT_CONTENT_FIELD_DATA);
    }

    /**
     * Returns the MIME type of the audio.
     * @return the MIME type
     */
    @NonNull
    public String getMimeType() {
        return getAttribute(PromptConstants.PROMPT_CONTENT_FIELD_MIME_TYPE);
    }
}
