package sujan.mcp.resources.provider;

import org.jspecify.annotations.NonNull;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Registry for resource manager providers.
 * Routes requests to appropriate providers based on URI scheme.
 * Supports multiple providers per scheme.
 */
public class ResourceManagerProviderRegistry {
    private final Map<String, List<ResourceManagerProvider>> providers = new HashMap<>();

    /**
     * Registers a provider for a specific URI scheme.
     * Multiple providers can be registered for the same scheme.
     * @param provider the provider to register
     */
    public void register(@NonNull ResourceManagerProvider provider) {
        providers.computeIfAbsent(provider.getScheme(), k -> new ArrayList<>()).add(provider);
    }

    /**
     * Gets all providers for the specified URI scheme.
     * @param scheme the URI scheme (e.g., "file", "s3")
     * @return list of providers for the scheme, or empty list if none found
     */
    @NonNull
    public List<ResourceManagerProvider> getProviders(@NonNull String scheme) {
        return providers.getOrDefault(scheme, new ArrayList<>());
    }

    /**
     * Gets all registered provider schemes.
     * @return collection of registered schemes
     */
    @NonNull
    public Collection<String> getRegisteredSchemes() {
        return providers.keySet();
    }

    /**
     * Gets a provider for the specified URI.
     * Extracts the scheme from the URI and returns the first matching provider.
     * @param uri the resource URI
     * @return the provider
     * @throws InvalidResourceURISchemeException if the URI scheme is not supported or invalid
     */
    @NonNull
    public ResourceManagerProvider getProviderForUri(@NonNull String uri) throws InvalidResourceURISchemeException {
        String scheme = extractScheme(uri);
        List<ResourceManagerProvider> schemeProviders = getProviders(scheme);
        
        if (schemeProviders.isEmpty()) {
            throw new InvalidResourceURISchemeException("Unsupported URI scheme: " + scheme);
        }
        
        return schemeProviders.get(0);
    }

    /**
     * Extracts the scheme from a URI.
     * @param uri the URI
     * @return the scheme (e.g., "file", "s3")
     * @throws InvalidResourceURISchemeException if the URI is malformed
     */
    private String extractScheme(@NonNull String uri) throws InvalidResourceURISchemeException {
        int colonIndex = uri.indexOf("://");
        if (colonIndex <= 0) {
            throw new InvalidResourceURISchemeException("Invalid URI format: " + uri);
        }
        return uri.substring(0, colonIndex);
    }
}
