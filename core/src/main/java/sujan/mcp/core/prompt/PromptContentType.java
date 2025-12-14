package sujan.mcp.core.prompt;

/**
 * Defines the types of content that can be included in a prompt message.
 * Each type corresponds to a specific {@link PromptContentBlock} implementation.
 */
public enum PromptContentType {
    /** Plain text content with template support */
    TEXT,
    /** Base64-encoded image data */
    IMAGE,
    /** Base64-encoded audio data */
    AUDIO,
    /** Reference link to an external resource */
    RESOURCE_LINK,
    /** Embedded text resource with URI */
    EMBEDDED_RESOURCE_TEXT,
    /** Embedded binary resource with URI */
    EMBEDDED_RESOURCE_BLOB,
}
