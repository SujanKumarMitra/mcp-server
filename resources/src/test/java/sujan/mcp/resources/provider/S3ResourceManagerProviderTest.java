package sujan.mcp.resources.provider;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3Uri;
import software.amazon.awssdk.services.s3.S3Utilities;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectResponse;
import software.amazon.awssdk.services.s3.model.HeadObjectRequest;
import software.amazon.awssdk.services.s3.model.HeadObjectResponse;
import software.amazon.awssdk.services.s3.model.ListObjectsV2Request;
import software.amazon.awssdk.services.s3.model.ListObjectsV2Response;
import software.amazon.awssdk.services.s3.model.S3Object;
import software.amazon.awssdk.core.ResponseInputStream;
import sujan.mcp.core.BackendException;
import sujan.mcp.core.pagination.PageToken;
import sujan.mcp.core.pagination.PageTokenCodec;
import sujan.mcp.core.resource.BlobResourceContents;
import sujan.mcp.core.resource.ListResourcesRequest;
import sujan.mcp.core.resource.ListResourcesResponse;
import sujan.mcp.core.resource.ReadResourceRequest;
import sujan.mcp.core.resource.ReadResourceResponse;
import sujan.mcp.core.resource.Resource;
import sujan.mcp.core.resource.ResourceContentType;
import sujan.mcp.core.resource.TextResourceContents;
import sujan.mcp.resources.constants.ResourceConstants;

import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@DisplayName("S3ResourceManagerProvider Tests")
class S3ResourceManagerProviderTest {
    private static final String BUCKET_NAME = "test-bucket";
    private static final String KEY_PREFIX = "resources/";
    
    @Mock
    private S3Client s3Client;
    
    @Mock
    private PageTokenCodec pageTokenCodec;
    
    private S3ResourceManagerProvider provider;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        provider = new S3ResourceManagerProvider(s3Client, BUCKET_NAME, KEY_PREFIX, pageTokenCodec);
    }

    @Test
    @DisplayName("should return correct scheme")
    void testGetScheme() {
        assertEquals("s3", provider.getScheme());
    }

    @Test
    @DisplayName("should list resources successfully")
    void testListResourcesSuccess() {
        // Arrange
        S3Object s3Object = S3Object.builder()
            .key("resources/file1.txt")
            .size(100L)
            .build();
        
        ListObjectsV2Response s3Response = ListObjectsV2Response.builder()
            .contents(s3Object)
            .isTruncated(false)
            .build();
        
        HeadObjectResponse headResponse = HeadObjectResponse.builder()
            .metadata(Map.of(
                ResourceConstants.NAME, "File 1",
                ResourceConstants.TITLE, "Test File",
                ResourceConstants.DESCRIPTION, "A test file",
                ResourceConstants.MIME_TYPE, "text/plain"
            ))
            .build();
        
        when(s3Client.listObjectsV2(any(ListObjectsV2Request.class))).thenReturn(s3Response);
        when(s3Client.headObject(any(HeadObjectRequest.class))).thenReturn(headResponse);
        
        // Act
        ListResourcesResponse response = provider.listResources(new ListResourcesRequest());
        
        // Assert
        assertNotNull(response);
        assertEquals(1, response.getResources().size());
        Resource resource = response.getResources().get(0);
        assertEquals("File 1", resource.getName());
        assertEquals("Test File", resource.getTitle());
        assertEquals("A test file", resource.getDescription());
        assertEquals("text/plain", resource.getMimeType());
        assertEquals(100L, resource.getSize());
    }

    @Test
    @DisplayName("should handle pagination with encoded cursor")
    void testListResourcesWithPagination() {
        // Arrange
        S3Object s3Object = S3Object.builder()
            .key("resources/file1.txt")
            .size(100L)
            .build();
        
        ListObjectsV2Response s3Response = ListObjectsV2Response.builder()
            .contents(s3Object)
            .isTruncated(true)
            .nextContinuationToken("next-token-123")
            .build();
        
        HeadObjectResponse headResponse = HeadObjectResponse.builder()
            .metadata(Map.of(ResourceConstants.NAME, "File 1"))
            .build();
        
        PageToken decodedToken = new PageToken();
        PageToken encodedToken = new PageToken();
        encodedToken.putData(ResourceConstants.CONTINUATION_TOKEN, "next-token-123");
        
        when(pageTokenCodec.decode("encoded-cursor")).thenReturn(decodedToken);
        when(pageTokenCodec.encode(any(PageToken.class))).thenReturn("new-encoded-cursor");
        when(s3Client.listObjectsV2(any(ListObjectsV2Request.class))).thenReturn(s3Response);
        when(s3Client.headObject(any(HeadObjectRequest.class))).thenReturn(headResponse);
        
        // Act
        ListResourcesRequest request = new ListResourcesRequest();
        request.setCursor("encoded-cursor");
        ListResourcesResponse response = provider.listResources(request);
        
        // Assert
        assertNotNull(response.getNextCursor());
        assertEquals("new-encoded-cursor", response.getNextCursor());
    }

    @Test
    @DisplayName("should throw exception when name metadata is missing")
    void testListResourcesMissingNameMetadata() {
        // Arrange
        S3Object s3Object = S3Object.builder()
            .key("resources/file1.txt")
            .size(100L)
            .build();
        
        ListObjectsV2Response s3Response = ListObjectsV2Response.builder()
            .contents(s3Object)
            .isTruncated(false)
            .build();
        
        HeadObjectResponse headResponse = HeadObjectResponse.builder()
            .metadata(Map.of())
            .build();
        
        when(s3Client.listObjectsV2(any(ListObjectsV2Request.class))).thenReturn(s3Response);
        when(s3Client.headObject(any(HeadObjectRequest.class))).thenReturn(headResponse);
        
        // Act & Assert
        ListResourcesRequest request = new ListResourcesRequest();
        assertThrows(BackendException.class, () -> 
            provider.listResources(request)
        );
    }

    @Test
    @DisplayName("should throw exception when metadata is null")
    void testListResourcesNullMetadata() {
        // Arrange
        S3Object s3Object = S3Object.builder()
            .key("resources/file1.txt")
            .size(100L)
            .build();
        
        ListObjectsV2Response s3Response = ListObjectsV2Response.builder()
            .contents(s3Object)
            .isTruncated(false)
            .build();
        
        HeadObjectResponse headResponse = HeadObjectResponse.builder()
            .metadata(null)
            .build();
        
        when(s3Client.listObjectsV2(any(ListObjectsV2Request.class))).thenReturn(s3Response);
        when(s3Client.headObject(any(HeadObjectRequest.class))).thenReturn(headResponse);
        
        // Act & Assert
        ListResourcesRequest request = new ListResourcesRequest();
        assertThrows(BackendException.class, () -> 
            provider.listResources(request)
        );
    }

    @Test
    @DisplayName("should read text resource successfully")
    void testReadTextResourceSuccess() throws Exception {
        // Arrange
        String textContent = "Hello, World!";
        byte[] contentBytes = textContent.getBytes();
        
        GetObjectResponse getResponse = GetObjectResponse.builder()
            .contentType("text/plain")
            .metadata(Map.of(ResourceConstants.CONTENT_TYPE, "text"))
            .build();
        
        ResponseInputStream<GetObjectResponse> responseStream = mock(ResponseInputStream.class);
        when(responseStream.response()).thenReturn(getResponse);
        when(responseStream.readAllBytes()).thenReturn(contentBytes);
        
        when(s3Client.getObject(any(GetObjectRequest.class))).thenReturn(responseStream);
        
        // Mock S3Uri parsing
        S3Utilities s3Utilities = mock(S3Utilities.class);
        S3Uri s3Uri = mock(S3Uri.class);
        when(s3Client.utilities()).thenReturn(s3Utilities);
        when(s3Utilities.parseUri(any())).thenReturn(s3Uri);
        when(s3Uri.bucket()).thenReturn(java.util.Optional.of(BUCKET_NAME));
        when(s3Uri.key()).thenReturn(java.util.Optional.of("resources/file.txt"));
        
        // Act
        ReadResourceResponse response = provider.readResource(
            new ReadResourceRequest("s3://test-bucket/resources/file.txt")
        );
        
        // Assert
        assertNotNull(response);
        assertEquals(1, response.getContents().size());
        assertEquals(textContent, ((TextResourceContents) response.getContents().get(0)).getText());
        assertEquals("text/plain", response.getContents().get(0).getMimeType());
    }

    @Test
    @DisplayName("should read blob resource successfully")
    void testReadBlobResourceSuccess() throws Exception {
        // Arrange
        byte[] blobContent = new byte[]{1, 2, 3, 4, 5};
        String encodedBlob = Base64.getEncoder().encodeToString(blobContent);
        
        GetObjectResponse getResponse = GetObjectResponse.builder()
            .contentType("application/octet-stream")
            .metadata(Map.of(ResourceConstants.CONTENT_TYPE, "blob"))
            .build();
        
        ResponseInputStream<GetObjectResponse> responseStream = mock(ResponseInputStream.class);
        when(responseStream.response()).thenReturn(getResponse);
        when(responseStream.readAllBytes()).thenReturn(blobContent);
        
        when(s3Client.getObject(any(GetObjectRequest.class))).thenReturn(responseStream);
        
        // Mock S3Uri parsing
        S3Utilities s3Utilities = mock(S3Utilities.class);
        S3Uri s3Uri = mock(S3Uri.class);
        when(s3Client.utilities()).thenReturn(s3Utilities);
        when(s3Utilities.parseUri(any())).thenReturn(s3Uri);
        when(s3Uri.bucket()).thenReturn(java.util.Optional.of(BUCKET_NAME));
        when(s3Uri.key()).thenReturn(java.util.Optional.of("resources/file.bin"));
        
        // Act
        ReadResourceResponse response = provider.readResource(
            new ReadResourceRequest("s3://test-bucket/resources/file.bin")
        );
        
        // Assert
        assertNotNull(response);
        assertEquals(1, response.getContents().size());
        assertEquals(encodedBlob, ((BlobResourceContents) response.getContents().get(0)).getBlob());
        assertEquals("application/octet-stream", response.getContents().get(0).getMimeType());
    }

    @Test
    @DisplayName("should throw exception for invalid content type")
    void testReadResourceInvalidContentType() throws Exception {
        // Arrange
        byte[] content = "test".getBytes();
        
        GetObjectResponse getResponse = GetObjectResponse.builder()
            .contentType("text/plain")
            .metadata(Map.of(ResourceConstants.CONTENT_TYPE, "invalid"))
            .build();
        
        ResponseInputStream<GetObjectResponse> responseStream = mock(ResponseInputStream.class);
        when(responseStream.response()).thenReturn(getResponse);
        when(responseStream.readAllBytes()).thenReturn(content);
        
        when(s3Client.getObject(any(GetObjectRequest.class))).thenReturn(responseStream);
        
        // Act & Assert
        assertThrows(BackendException.class, () -> 
            provider.readResource(new ReadResourceRequest("s3://test-bucket/resources/file.txt"))
        );
    }

    @Test
    @DisplayName("should throw exception when content type metadata is missing")
    void testReadResourceMissingContentTypeMetadata() throws Exception {
        // Arrange
        byte[] content = "test".getBytes();
        
        GetObjectResponse getResponse = GetObjectResponse.builder()
            .contentType("text/plain")
            .metadata(Map.of())
            .build();
        
        ResponseInputStream<GetObjectResponse> responseStream = mock(ResponseInputStream.class);
        when(responseStream.response()).thenReturn(getResponse);
        when(responseStream.readAllBytes()).thenReturn(content);
        
        when(s3Client.getObject(any(GetObjectRequest.class))).thenReturn(responseStream);
        
        // Act & Assert
        assertThrows(BackendException.class, () -> 
            provider.readResource(new ReadResourceRequest("s3://test-bucket/resources/file.txt"))
        );
    }
}
