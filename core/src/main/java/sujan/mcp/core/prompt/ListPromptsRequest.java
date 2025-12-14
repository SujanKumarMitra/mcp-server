package sujan.mcp.core.prompt;

import lombok.Data;
import org.jspecify.annotations.Nullable;

/**
 * Request to list available prompts with optional pagination.
 */
@Data
public class ListPromptsRequest {
    /** Optional cursor for pagination (opaque token from previous response) */
    @Nullable
    private String cursor;
}
