package sujan.mcp.prompts;

import org.junit.jupiter.api.Test;
import sujan.mcp.core.prompt.*;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class PromptFormatterTest {

    @Test
    void createContentBlock_textWithoutTemplate() {
        byte[] content = "Hello World".getBytes(StandardCharsets.UTF_8);
        
        PromptContentBlock result = PromptFormatter.createContentBlock("text", content, null, null);
        
        assertInstanceOf(TextPromptContent.class, result);
        assertEquals("Hello World", ((TextPromptContent) result).getText());
    }

    @Test
    void createContentBlock_textWithTemplate() {
        byte[] content = "Hello {{name}}!".getBytes(StandardCharsets.UTF_8);
        Map<String, String> arguments = Map.of("name", "John");
        
        PromptContentBlock result = PromptFormatter.createContentBlock("text", content, null, arguments);
        
        assertInstanceOf(TextPromptContent.class, result);
        assertEquals("Hello John!", ((TextPromptContent) result).getText());
    }

    @Test
    void createContentBlock_textWithMultipleTemplates() {
        byte[] content = "{{greeting}} {{name}}, today is {{day}}".getBytes(StandardCharsets.UTF_8);
        Map<String, String> arguments = Map.of(
            "greeting", "Hello",
            "name", "Alice", 
            "day", "Monday"
        );
        
        PromptContentBlock result = PromptFormatter.createContentBlock("text", content, null, arguments);
        
        assertEquals("Hello Alice, today is Monday", ((TextPromptContent) result).getText());
    }

    @Test
    void createContentBlock_textWithNullArgument() {
        byte[] content = "Hello {{name}}!".getBytes(StandardCharsets.UTF_8);
        Map<String, String> arguments = new HashMap<>();
        arguments.put("name", null);
        
        MissingPromptArgumentException exception = assertThrows(
            MissingPromptArgumentException.class,
            () -> PromptFormatter.createContentBlock("text", content, null, arguments)
        );
        
        assertEquals("name", exception.getArgumentName());
    }

    @Test
    void createContentBlock_textWithEmptyArguments() {
        byte[] content = "Hello {{name}}!".getBytes(StandardCharsets.UTF_8);
        
        MissingPromptArgumentException exception = assertThrows(
            MissingPromptArgumentException.class,
            () -> PromptFormatter.createContentBlock("text", content, null, Map.of())
        );
        
        assertEquals("name", exception.getArgumentName());
    }

    @Test
    void createContentBlock_textWithMissingArgument() {
        byte[] content = "Hello {{name}}!".getBytes(StandardCharsets.UTF_8);
        
        MissingPromptArgumentException exception = assertThrows(
            MissingPromptArgumentException.class,
            () -> PromptFormatter.createContentBlock("text", content, null, null)
        );
        
        assertEquals("name", exception.getArgumentName());
    }

    @Test
    void createContentBlock_image() {
        byte[] content = "image-data".getBytes(StandardCharsets.UTF_8);
        String expectedBase64 = Base64.getEncoder().encodeToString(content);
        
        PromptContentBlock result = PromptFormatter.createContentBlock("image", content, "image/png", null);
        
        assertInstanceOf(ImagePromptContent.class, result);
        ImagePromptContent imageContent = (ImagePromptContent) result;
        assertEquals(expectedBase64, imageContent.getData());
        assertEquals("image/png", imageContent.getMimeType());
    }

    @Test
    void createContentBlock_audio() {
        byte[] content = "audio-data".getBytes(StandardCharsets.UTF_8);
        String expectedBase64 = Base64.getEncoder().encodeToString(content);
        
        PromptContentBlock result = PromptFormatter.createContentBlock("audio", content, "audio/mp3", null);
        
        assertInstanceOf(AudioPromptContent.class, result);
        AudioPromptContent audioContent = (AudioPromptContent) result;
        assertEquals(expectedBase64, audioContent.getData());
        assertEquals("audio/mp3", audioContent.getMimeType());
    }

    @Test
    void createContentBlock_unsupportedType() {
        byte[] content = "test".getBytes(StandardCharsets.UTF_8);
        
        UnsupportedPromptContentTypeException exception = assertThrows(
            UnsupportedPromptContentTypeException.class,
            () -> PromptFormatter.createContentBlock("video", content, null, null)
        );
        
        assertEquals("Content type not supported: video", exception.getMessage());
    }
}
