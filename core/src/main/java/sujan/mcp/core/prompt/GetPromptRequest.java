package sujan.mcp.core.prompt;

import lombok.Data;
import org.jspecify.annotations.NonNull;

import java.util.Map;

/**
 * Request to retrieve a specific prompt with argument values.
 */
@Data
public class GetPromptRequest {
    /** The name of the prompt to retrieve */
    @NonNull
    private String name;
    /** Map of argument names to values */
    @NonNull
    private Map<String, String> arguments;

    /**
     * Constructs a new get prompt request.
     * @param name the prompt name
     * @param arguments the argument values
     */
    public GetPromptRequest(@NonNull String name, @NonNull Map<String, String> arguments) {
        this.name = name;
        this.arguments = arguments;
    }
}
