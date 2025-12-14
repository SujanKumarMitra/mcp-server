package sujan.mcp.prompts;

import sujan.mcp.core.prompt.*;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Map;

public class PromptFormatter {

    public static PromptContentBlock createContentBlock(String contentType, byte[] content, String mimeType, Map<String, String> arguments) {
        switch (contentType) {
            case "text":
                String processedText = processTemplate(new String(content, StandardCharsets.UTF_8), arguments);
                return new TextPromptContent(processedText);
            case "image":
                String base64Image = Base64.getEncoder().encodeToString(content);
                return new ImagePromptContent(base64Image, mimeType);
            case "audio":
                String base64Audio = Base64.getEncoder().encodeToString(content);
                return new AudioPromptContent(base64Audio, mimeType);
            default:
                throw new UnsupportedPromptContentTypeException("Content type not supported: " + contentType);
        }
    }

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
