package sujan.mcp.core.resource;

import lombok.Data;
import lombok.ToString;
import org.jspecify.annotations.NonNull;
import sujan.mcp.core.constants.ResourceConstants;

/**
 * Blob resource content - base64-encoded binary data.
 */
@Data
@ToString(callSuper = true)
public class BlobResourceContents extends ResourceContents {
    /**
     * Constructs a new blob resource content.
     * @param uri the resource URI
     * @param blob the base64-encoded binary data
     */
    public BlobResourceContents(@NonNull String uri, @NonNull String blob) {
        super(ResourceContentType.BLOB, uri);
        putAttribute(ResourceConstants.RESOURCE_CONTENT_FIELD_BLOB, blob);
    }

    /**
     * Returns the base64-encoded blob content.
     * @return the blob
     */
    @NonNull
    public String getBlob() {
        return getAttribute(ResourceConstants.RESOURCE_CONTENT_FIELD_BLOB);
    }
}
