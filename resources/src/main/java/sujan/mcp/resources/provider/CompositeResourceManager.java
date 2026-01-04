package sujan.mcp.resources.provider;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import sujan.mcp.core.pagination.PageToken;
import sujan.mcp.core.pagination.PageTokenCodec;
import sujan.mcp.core.pagination.BadTokenException;
import sujan.mcp.core.resource.ListResourcesRequest;
import sujan.mcp.core.resource.ListResourcesResponse;
import sujan.mcp.core.resource.ReadResourceRequest;
import sujan.mcp.core.resource.ReadResourceResponse;
import sujan.mcp.core.resource.Resource;
import sujan.mcp.core.resource.ResourceManager;
import sujan.mcp.core.McpException;

import java.util.ArrayList;
import java.util.List;

/**
 * Composite resource manager that aggregates multiple resource manager providers.
 * Uses sequential exhaustion pagination across multiple providers.
 */
public class CompositeResourceManager implements ResourceManager {
    private static final String SCHEME_KEY = "scheme";
    private static final String INDEX_KEY = "index";
    private static final String CURSOR_KEY = "cursor";

    private final ResourceManagerProviderRegistry registry;
    private final PageTokenCodec pageTokenCodec;

    /**
     * Constructs a new CompositeResourceManager.
     * @param registry the provider registry
     * @param pageTokenCodec for cursor encoding/decoding
     */
    public CompositeResourceManager(
        @NonNull ResourceManagerProviderRegistry registry,
        @NonNull PageTokenCodec pageTokenCodec
    ) {
        this.registry = registry;
        this.pageTokenCodec = pageTokenCodec;
    }

    @Override
    @NonNull
    public ListResourcesResponse listResources(@Nullable ListResourcesRequest request) throws McpException {
        List<String> providerSchemes = new ArrayList<>(registry.getRegisteredSchemes());

        String cursor = request != null ? request.getCursor() : null;
        PageToken token = cursor != null ? pageTokenCodec.decode(cursor) : new PageToken();
        
        String currentScheme = token.getData(SCHEME_KEY);
        int providerIndex = 0;
        if (currentScheme != null && token.getData(INDEX_KEY) != null) {
            try {
                providerIndex = Integer.parseInt(token.getData(INDEX_KEY));
            } catch (NumberFormatException e) {
                throw new BadTokenException("Invalid provider index in cursor: " + token.getData(INDEX_KEY));
            }
        }
        String providerCursor = token.getData(CURSOR_KEY);
        
        int schemeIndex = currentScheme != null ? providerSchemes.indexOf(currentScheme) : 0;
        
        List<Resource> allResources = new ArrayList<>();
        String nextCursor = null;

        for (int s = schemeIndex; s < providerSchemes.size(); s++) {
            String scheme = providerSchemes.get(s);
            List<ResourceManagerProvider> schemeProviders = registry.getProviders(scheme);
            
            for (int p = (s == schemeIndex ? providerIndex : 0); p < schemeProviders.size(); p++) {
                ResourceManagerProvider provider = schemeProviders.get(p);
                
                ListResourcesRequest providerRequest = new ListResourcesRequest();
                if (s == schemeIndex && p == providerIndex) {
                    providerRequest.setCursor(providerCursor);
                }
                
                ListResourcesResponse response = provider.listResources(providerRequest);
                allResources.addAll(response.getResources());
                
                if (response.getNextCursor() != null) {
                    PageToken nextToken = new PageToken();
                    nextToken.putData(SCHEME_KEY, scheme);
                    nextToken.putData(INDEX_KEY, String.valueOf(p));
                    nextToken.putData(CURSOR_KEY, response.getNextCursor());
                    nextCursor = pageTokenCodec.encode(nextToken);
                    
                    ListResourcesResponse result = new ListResourcesResponse(allResources);
                    result.setNextCursor(nextCursor);
                    return result;
                }
            }
        }
        
        ListResourcesResponse result = new ListResourcesResponse(allResources);
        result.setNextCursor(null);
        return result;
    }

    @Override
    @NonNull
    public ReadResourceResponse readResource(@NonNull ReadResourceRequest request) throws McpException {
        ResourceManagerProvider provider = registry.getProviderForUri(request.getUri());
        return provider.readResource(request);
    }
}
