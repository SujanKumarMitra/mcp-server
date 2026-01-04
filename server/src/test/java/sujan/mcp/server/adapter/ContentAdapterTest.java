package sujan.mcp.server.adapter;

import io.modelcontextprotocol.spec.McpSchema;
import org.junit.jupiter.api.Test;
import sujan.mcp.core.prompt.*;

import static org.junit.jupiter.api.Assertions.*;

class ContentAdapterTest {

    @Test
    void toMcpContent_convertsTextContent() {
        TextPromptContent content = new TextPromptContent("Hello world");

        McpSchema.Content result = ContentAdapter.toMcpContent(content);

        assertInstanceOf(McpSchema.TextContent.class, result);
        assertEquals("Hello world", ((McpSchema.TextContent) result).text());
    }

    @Test
    void toMcpContent_convertsImageContent() {
        ImagePromptContent content = new ImagePromptContent("base64data", "image/png");

        McpSchema.Content result = ContentAdapter.toMcpContent(content);

        assertInstanceOf(McpSchema.ImageContent.class, result);
        McpSchema.ImageContent imageContent = (McpSchema.ImageContent) result;
        assertEquals("base64data", imageContent.data());
        assertEquals("image/png", imageContent.mimeType());
    }

    @Test
    void toMcpContent_convertsAudioContent() {
        AudioPromptContent content = new AudioPromptContent("audiobase64", "audio/mp3");

        McpSchema.Content result = ContentAdapter.toMcpContent(content);

        assertInstanceOf(McpSchema.AudioContent.class, result);
        McpSchema.AudioContent audioContent = (McpSchema.AudioContent) result;
        assertEquals("audiobase64", audioContent.data());
        assertEquals("audio/mp3", audioContent.mimeType());
    }

    @Test
    void toMcpContent_convertsResourceLink() {
        ResourceLinkPromptContent content = new ResourceLinkPromptContent("test-resource", "file:///test.txt");
        content.setTitle("Test Title");
        content.setDescription("Test Description");

        McpSchema.Content result = ContentAdapter.toMcpContent(content);

        assertInstanceOf(McpSchema.ResourceLink.class, result);
        McpSchema.ResourceLink link = (McpSchema.ResourceLink) result;
        assertEquals("file:///test.txt", link.uri());
        assertEquals("test-resource", link.name());
        assertEquals("Test Description", link.description());
    }

    @Test
    void toMcpContent_convertsEmbeddedTextResource() {
        EmbeddedTextResourceContent content = new EmbeddedTextResourceContent("file content", "file:///test.txt");

        McpSchema.Content result = ContentAdapter.toMcpContent(content);

        assertInstanceOf(McpSchema.EmbeddedResource.class, result);
        McpSchema.EmbeddedResource embedded = (McpSchema.EmbeddedResource) result;
        assertInstanceOf(McpSchema.TextResourceContents.class, embedded.resource());
        McpSchema.TextResourceContents text = (McpSchema.TextResourceContents) embedded.resource();
        assertEquals("file:///test.txt", text.uri());
        assertEquals("file content", text.text());
    }

    @Test
    void toMcpContent_convertsEmbeddedBlobResource() {
        EmbeddedBlobResourceContent content = new EmbeddedBlobResourceContent("blobdata", "file:///test.bin");

        McpSchema.Content result = ContentAdapter.toMcpContent(content);

        assertInstanceOf(McpSchema.EmbeddedResource.class, result);
        McpSchema.EmbeddedResource embedded = (McpSchema.EmbeddedResource) result;
        assertInstanceOf(McpSchema.BlobResourceContents.class, embedded.resource());
        McpSchema.BlobResourceContents blob = (McpSchema.BlobResourceContents) embedded.resource();
        assertEquals("file:///test.bin", blob.uri());
        assertEquals("blobdata", blob.blob());
    }
}
