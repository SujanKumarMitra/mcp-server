package sujan.mcp.prompts;

import sujan.mcp.core.prompt.*;
import sujan.mcp.prompts.constants.PromptsConstants;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Map;

/**
 * Formats and processes prompt content from raw bytes to {@link PromptContentBlock} objects.
 * Handles template processing for text content and base64 encoding for binary content.
 */
public class PromptFormatter {

    /**
     * Creates a content block from raw content bytes based on content type.
     * 
     * @param contentType the type of content (text, image, audio)
     * @param content the raw content bytes
     * @param mimeType the MIME type (required for image/audio)
     * @param arguments the arguments for template processing
     * @return the appropriate PromptContentBlock implementation
     * @throws UnsupportedPromptContentTypeException if content type is not recognized
     * @throws MissingPromptArgumentException if template placeholders are missing arguments
     */
    public static PromptContentBlock createContentBlock(String contentType, byte[] content, String mimeType, Map<String, String> arguments) {
        switch (contentType) {
            case PromptsConstants.CONTENT_TYPE_TEXT:
                String processedText = processTemplate(new String(content, StandardCharsets.UTF_8), arguments);
                return new TextPromptContent(processedText);
            case PromptsConstants.CONTENT_TYPE_IMAGE:
                String base64Image = Base64.getEncoder().encodeToString(content);
                return new ImagePromptContent(base64Image, mimeType);
            case PromptsConstants.CONTENT_TYPE_AUDIO:
                String base64Audio = Base64.getEncoder().encodeToString(content);
                return new AudioPromptContent(base64Audio, mimeType);
            default:
                throw new UnsupportedPromptContentTypeException("Content type not supported: " + contentType);
        }
    }

    /**
     * Processes template placeholders in text content.
     * Replaces {{variableName}} with corresponding argument values.
     * 
     * @param template the template text with placeholders
     * @param arguments the argument values
     * @return the processed text with substituted values
     * @throws MissingPromptArgumentException if a placeholder has no corresponding argument
     */
    private static String processTemplate(String template, Map<String, String> arguments) {
        if (arguments == null) {
            arguments = Map.of();
        }

        String result = template;
        
        // Find all placeholders in template
        int start = 0;
        while ((start = template.indexOf("{{", start)) != -1) {
            int end = template.indexOf("}}", start + 2);
            if (end == -1) break;
            
            String variableName = template.substring(start + 2, end);
            
            if (!arguments.containsKey(variableName)) {
                throw new MissingPromptArgumentException(variableName);
            }
            
            String value = arguments.get(variableName);
            if (value == null) {
                throw new MissingPromptArgumentException(variableName);
            }
            
            String placeholder = "{{" + variableName + "}}";
            result = result.replace(placeholder, value);
            
            start = end + 2;
        }
        
        return result;
    }
}
