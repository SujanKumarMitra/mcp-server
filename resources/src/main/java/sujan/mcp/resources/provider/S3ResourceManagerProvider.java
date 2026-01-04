package sujan.mcp.resources.provider;

import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import software.amazon.awssdk.core.ResponseInputStream;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3Uri;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectResponse;
import software.amazon.awssdk.services.s3.model.HeadObjectRequest;
import software.amazon.awssdk.services.s3.model.HeadObjectResponse;
import software.amazon.awssdk.services.s3.model.ListObjectsV2Request;
import software.amazon.awssdk.services.s3.model.ListObjectsV2Response;
import software.amazon.awssdk.services.s3.model.S3Object;
import sujan.mcp.core.BackendException;
import sujan.mcp.core.McpException;
import sujan.mcp.core.pagination.PageToken;
import sujan.mcp.core.pagination.PageTokenCodec;
import sujan.mcp.core.resource.BlobResourceContents;
import sujan.mcp.core.resource.ListResourcesRequest;
import sujan.mcp.core.resource.ListResourcesResponse;
import sujan.mcp.core.resource.ReadResourceRequest;
import sujan.mcp.core.resource.ReadResourceResponse;
import sujan.mcp.core.resource.Resource;
import sujan.mcp.core.resource.ResourceContentType;
import sujan.mcp.core.resource.ResourceNotFoundException;
import sujan.mcp.core.resource.TextResourceContents;
import sujan.mcp.resources.constants.ResourceConstants;

import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.StringJoiner;

import static java.nio.charset.StandardCharsets.UTF_8;

/**
 * AWS S3 resource manager provider.
 * Provides access to objects in an S3 bucket.
 */
@Slf4j
public class S3ResourceManagerProvider implements ResourceManagerProvider {
    private final S3Client s3Client;
    private final String bucketName;
    private final String keyPrefix;
    private final PageTokenCodec pageTokenCodec;

    /**
     * Constructs a new S3ResourceManagerProvider.
     * @param s3Client the S3 client
     * @param bucketName the S3 bucket name
     * @param keyPrefix optional prefix for S3 keys (can be null or empty)
     * @param pageTokenCodec the page token codec for cursor encoding/decoding
     */
    public S3ResourceManagerProvider(
        @NonNull S3Client s3Client,
        @NonNull String bucketName,
        @Nullable String keyPrefix,
        @NonNull PageTokenCodec pageTokenCodec
    ) {
        this.s3Client = s3Client;
        this.bucketName = bucketName;
        this.keyPrefix = keyPrefix != null ? keyPrefix : "";
        this.pageTokenCodec = pageTokenCodec;
    }

    @Override
    @NonNull
    public String getScheme() {
        return "s3";
    }

    @Override
    @NonNull
    public ListResourcesResponse listResources(@NonNull ListResourcesRequest request) throws McpException {
        try {
            log.info("Received {}", request);
            ListObjectsV2Response response = fetchS3Objects(request.getCursor());
            log.info("Received response from S3.ListObjectsV2 with {}", response);
            
            List<Resource> resources = buildResourcesFromS3Objects(response.contents());
            
            ListResourcesResponse result = new ListResourcesResponse(resources);
            if (response.isTruncated()) {
                PageToken pageToken = new PageToken();
                pageToken.putData(ResourceConstants.CONTINUATION_TOKEN, response.nextContinuationToken());
                String encodedCursor = pageTokenCodec.encode(pageToken);
                result.setNextCursor(encodedCursor);
            }
            log.info("Returning {}", result);
            return result;
        } catch (McpException e) {
            throw e;
        } catch (Exception e) {
            throw new BackendException("Failed to list S3 resources: " + e.getMessage(), e);
        }
    }

    private ListObjectsV2Response fetchS3Objects(@Nullable String encodedCursor) {
        ListObjectsV2Request.Builder requestBuilder = ListObjectsV2Request.builder()
            .bucket(bucketName)
            .prefix(keyPrefix);
        
        if (encodedCursor != null) {
            PageToken pageToken = pageTokenCodec.decode(encodedCursor);
            String token = pageToken.getData(ResourceConstants.CONTINUATION_TOKEN);
            if (token != null) {
                requestBuilder.continuationToken(token);
            }
        }
        
        ListObjectsV2Request request = requestBuilder.build();
        log.info("Running S3.ListObjectsV2 with {}", request);
        return s3Client.listObjectsV2(request);
    }

    private List<Resource> buildResourcesFromS3Objects(List<S3Object> s3Objects) {
        List<Resource> resources = new ArrayList<>();
        for (S3Object s3Object : s3Objects) {
            HeadObjectResponse headResponse = s3Client.headObject(
                HeadObjectRequest.builder()
                    .bucket(bucketName)
                    .key(s3Object.key())
                    .build()
            );
            
            Resource resource = buildResource(s3Object, headResponse);
            resources.add(resource);
        }
        return resources;
    }

    private Resource buildResource(S3Object s3Object, HeadObjectResponse headResponse) {
        String uri = "s3://" + bucketName + "/" + urlEncodeKey(s3Object);
        String name = extractName(s3Object, headResponse);
        
        Resource resource = new Resource(uri, name);
        resource.setSize(s3Object.size());
        
        if (headResponse.metadata() != null) {
            applyMetadata(resource, headResponse.metadata());
        }
        
        return resource;
    }

    private String extractName(S3Object s3Object, HeadObjectResponse headResponse) {
        if (headResponse.metadata() == null) {
            throw new BackendException("Missing metadata for S3 object: " + s3Object.key());
        }
        
        String nameMetadata = headResponse.metadata().get(ResourceConstants.NAME);
        if (nameMetadata == null) {
            throw new BackendException("Missing name metadata: " + ResourceConstants.NAME + " for S3 object: " + s3Object.key());
        }
        
        return nameMetadata;
    }

    private void applyMetadata(Resource resource, java.util.Map<String, String> metadata) {
        String title = metadata.get(ResourceConstants.TITLE);
        if (title != null) {
            resource.setTitle(title);
        }
        
        String description = metadata.get(ResourceConstants.DESCRIPTION);
        if (description != null) {
            resource.setDescription(description);
        }
        
        String mimeType = metadata.get(ResourceConstants.MIME_TYPE);
        if (mimeType != null) {
            resource.setMimeType(mimeType);
        }
    }

    private StringJoiner urlEncodeKey(S3Object s3Object) {
        String[] segments = s3Object.key().split("/");
        StringJoiner encodedPath = new StringJoiner("/");
        for (int i = 0; i < segments.length; i++) {
            encodedPath.add(URLEncoder.encode(segments[i], UTF_8));
        }
        return encodedPath;
    }

    @Override
    @NonNull
    public ReadResourceResponse readResource(@NonNull ReadResourceRequest request) throws McpException {
        try {
            log.info("Received {}", request);
            S3Uri s3Uri = parseAndValidateUri(request.getUri());
            GetObjectRequest getObjectRequest = createGetObjectRequest(s3Uri);

            log.info("Running S3.GetObject with {}", getObjectRequest);
            ResponseInputStream<GetObjectResponse> objectInputStream = s3Client.getObject(getObjectRequest);
            log.info("Received response from S3.GetObject with {}", objectInputStream.response());

            byte[] content = objectInputStream.readAllBytes();
            objectInputStream.close();
            log.info("Received response from S3.GetObject {}", objectInputStream.response());
            
            ReadResourceResponse result = buildResourceResponse(request.getUri(), content, objectInputStream.response());
            log.info("Returning {}", result);
            return result;
        } catch (Exception e) {
            if (e.getMessage() != null && e.getMessage().contains("NoSuchKey")) {
                throw new ResourceNotFoundException("S3 object not found: " + request.getUri());
            }
            throw new BackendException("Failed to read S3 resource: " + e.getMessage(), e);
        }
    }

    private byte[] fetchS3ObjectContent(ResponseInputStream<GetObjectResponse> objectResponse) throws Exception {
        byte[] content = objectResponse.readAllBytes();
        objectResponse.close();
        return content;
    }

    private GetObjectRequest createGetObjectRequest(S3Uri s3Uri) {
        GetObjectRequest getObjectRequest = GetObjectRequest.builder()
            .bucket(s3Uri.bucket().get())
            .key(s3Uri.key().get())
            .build();
        return getObjectRequest;
    }

    private ReadResourceResponse buildResourceResponse(String uri, byte[] content, GetObjectResponse response) {
        String contentType = response.contentType();
        String contentTypeMetadata = response.metadata() != null 
            ? response.metadata().get(ResourceConstants.CONTENT_TYPE)
            : null;
        
        ResourceContentType resourceContentType = parseContentType(contentTypeMetadata);
        
        if (resourceContentType == ResourceContentType.TEXT) {
            return createTextResourceResponse(uri, content, contentType);
        } else {
            return createBlobResourceResponse(uri, content, contentType);
        }
    }

    private ResourceContentType parseContentType(@Nullable String contentTypeMetadata) {
        if (contentTypeMetadata == null) {
            throw new BackendException("Missing content type metadata: " + ResourceConstants.CONTENT_TYPE);
        }
        
        try {
            return ResourceContentType.valueOf(contentTypeMetadata.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new BackendException("Invalid content type: " + contentTypeMetadata, e);
        }
    }

    private ReadResourceResponse createTextResourceResponse(String uri, byte[] content, @Nullable String contentType) {
        TextResourceContents textContent = new TextResourceContents(uri, new String(content, UTF_8));
        if (contentType != null) {
            textContent.setMimeType(contentType);
        }
        return new ReadResourceResponse(List.of(textContent));
    }

    private ReadResourceResponse createBlobResourceResponse(String uri, byte[] content, @Nullable String contentType) {
        BlobResourceContents blobContent = new BlobResourceContents(
            uri,
            Base64.getEncoder().encodeToString(content)
        );
        if (contentType != null) {
            blobContent.setMimeType(contentType);
        }
        return new ReadResourceResponse(List.of(blobContent));
    }

    /**
     * Extracts the S3 key from an S3 URI.
     * @param uri the S3 URI (e.g., s3://bucket/key)
     * @return the S3 key
     * @throws InvalidResourceURISchemeException if the URI is invalid
     */
    private S3Uri parseAndValidateUri(@NonNull String uri) throws InvalidResourceURISchemeException {
        try {
            S3Uri s3Uri = s3Client.utilities().parseUri(URI.create(uri));
            
            if (s3Uri.bucket().isEmpty()) {
                throw new InvalidResourceURISchemeException("Invalid S3 URI: missing bucket");
            }
            
            if (s3Uri.key().isEmpty()) {
                throw new InvalidResourceURISchemeException("Invalid S3 URI: missing key");
            }
            
            return s3Uri;
        } catch (Exception e) {
            throw new InvalidResourceURISchemeException("Invalid S3 URI: " + uri, e);
        }
    }
}
