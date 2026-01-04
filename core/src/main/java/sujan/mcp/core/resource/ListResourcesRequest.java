package sujan.mcp.core.resource;

import lombok.Data;
import org.jspecify.annotations.Nullable;

/**
 * Request to list available resources.
 * Supports pagination via optional cursor.
 */
@Data
public class ListResourcesRequest {
    /**
     * Optional cursor for pagination to retrieve the next page of results
     */
    @Nullable
    String cursor;
}
