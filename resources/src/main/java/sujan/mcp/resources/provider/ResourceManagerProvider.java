package sujan.mcp.resources.provider;

import org.jspecify.annotations.NonNull;
import sujan.mcp.core.resource.ResourceManager;

/**
 * Interface for resource manager providers.
 * Implementations provide resources from different sources (file, S3, etc.).
 */
public interface ResourceManagerProvider extends ResourceManager {
    /**
     * Returns the URI scheme this provider handles (e.g., "file", "s3").
     * @return the URI scheme
     */
    @NonNull
    String getScheme();
}
