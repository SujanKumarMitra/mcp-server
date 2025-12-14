package sujan.mcp.core.prompt;

import lombok.Data;
import org.jspecify.annotations.NonNull;

import java.util.Map;

@Data
public class GetPromptRequest {
    @NonNull
    private String name;
    @NonNull
    private Map<String, String> arguments;

    public GetPromptRequest(@NonNull String name, @NonNull Map<String, String> arguments) {
        this.name = name;
        this.arguments = arguments;
    }
}
