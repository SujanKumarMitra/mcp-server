package sujan.mcp.core.prompt;

import org.jspecify.annotations.NonNull;
import sujan.mcp.core.constants.PromptConstants;

/**
 * Image content block with base64-encoded data.
 * Supports standard image MIME types (e.g., image/png, image/jpeg).
 */
public class ImagePromptContent extends PromptContentBlock {
    /**
     * Constructs a new image content block.
     * @param data the base64-encoded image data
     * @param mimeType the MIME type (e.g., "image/png")
     */
    public ImagePromptContent(@NonNull String data, @NonNull String mimeType) {
        super(PromptContentType.IMAGE);
        putAttribute(PromptConstants.PROMPT_CONTENT_FIELD_DATA, data);
        putAttribute(PromptConstants.PROMPT_CONTENT_FIELD_MIME_TYPE, mimeType);
    }

    /**
     * Returns the base64-encoded image data.
     * @return the image data
     */
    @NonNull
    public String getData() {
        return getAttribute(PromptConstants.PROMPT_CONTENT_FIELD_DATA);
    }

    /**
     * Returns the MIME type of the image.
     * @return the MIME type
     */
    @NonNull
    public String getMimeType() {
        return getAttribute(PromptConstants.PROMPT_CONTENT_FIELD_MIME_TYPE);
    }
}
