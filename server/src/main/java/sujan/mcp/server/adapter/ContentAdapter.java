package sujan.mcp.server.adapter;

import io.modelcontextprotocol.spec.McpSchema;
import sujan.mcp.core.prompt.*;

/**
 * Converts domain content blocks to MCP schema content types.
 */
public final class ContentAdapter {

    private ContentAdapter() {}

    public static McpSchema.Content toMcpContent(PromptContentBlock block) {
        return switch (block.getType()) {
            case TEXT -> new McpSchema.TextContent(((TextPromptContent) block).getText());
            case IMAGE -> {
                ImagePromptContent img = (ImagePromptContent) block;
                yield new McpSchema.ImageContent(null, img.getData(), img.getMimeType());
            }
            case AUDIO -> {
                AudioPromptContent audio = (AudioPromptContent) block;
                yield new McpSchema.AudioContent(null, audio.getData(), audio.getMimeType());
            }
            case RESOURCE_LINK -> {
                ResourceLinkPromptContent link = (ResourceLinkPromptContent) block;
                yield McpSchema.ResourceLink.builder()
                        .uri(link.getUri())
                        .name(link.getName())
                        .title(link.getTitle())
                        .description(link.getDescription())
                        .build();
            }
            case EMBEDDED_RESOURCE_TEXT -> {
                EmbeddedTextResourceContent text = (EmbeddedTextResourceContent) block;
                yield new McpSchema.EmbeddedResource(null,
                        new McpSchema.TextResourceContents(text.getUri(), text.getMimeType(), text.getText()));
            }
            case EMBEDDED_RESOURCE_BLOB -> {
                EmbeddedBlobResourceContent blob = (EmbeddedBlobResourceContent) block;
                yield new McpSchema.EmbeddedResource(null,
                        new McpSchema.BlobResourceContents(blob.getUri(), blob.getMimeType(), blob.getBlob()));
            }
        };
    }
}
