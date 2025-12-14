package sujan.mcp.core.prompt;

import lombok.Data;
import org.jspecify.annotations.Nullable;

@Data
public class ListPromptsRequest {
    @Nullable
    private String cursor;
}
