package sujan.mcp.prompts;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.MockitoAnnotations;
import software.amazon.awssdk.core.ResponseInputStream;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.*;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3Uri;
import software.amazon.awssdk.services.s3.S3Utilities;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectResponse;
import sujan.mcp.core.Role;
import sujan.mcp.core.pagination.PageToken;
import sujan.mcp.core.pagination.PageTokenCodec;
import sujan.mcp.core.prompt.*;
import sujan.mcp.prompts.constants.PromptsConstants;

import java.io.ByteArrayInputStream;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.when;

class AWSPromptManagerTest {

    @Mock
    private DynamoDbClient dynamoDb;
    
    @Mock
    private S3Client s3Client;
    
    @Mock
    private S3Utilities s3Utilities;
    
    @Mock
    private PageTokenCodec tokenCodec;
    
    private AWSPromptManager awsPromptManager;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        awsPromptManager = new AWSPromptManager(dynamoDb, s3Client, tokenCodec, "test-table", "test-bucket");
    }

    @Test
    void listPrompts_returnsPromptsWithoutCursor() {
        // Given
        ScanResponse scanResponse = ScanResponse.builder()
            .items(List.of(
                Map.of(
                    "name", AttributeValue.builder().s("prompt1").build(),
                    "title", AttributeValue.builder().s("Test Prompt").build(),
                    "description", AttributeValue.builder().s("A test prompt").build()
                )
            ))
            .build();
        
        when(dynamoDb.scan(any(ScanRequest.class))).thenReturn(scanResponse);
        
        Prompt mockPrompt = new Prompt("prompt1");
        mockPrompt.setTitle("Test Prompt");
        mockPrompt.setDescription("A test prompt");
        
        try (MockedStatic<PromptMapper> mockedMapper = mockStatic(PromptMapper.class)) {
            mockedMapper.when(() -> PromptMapper.fromDynamoDbItem(any())).thenReturn(mockPrompt);
            
            // When
            ListPromptsResponse response = awsPromptManager.listPrompts(new ListPromptsRequest());
            
            // Then
            assertEquals(1, response.getPrompts().size());
            assertEquals("prompt1", response.getPrompts().get(0).getName());
            assertEquals("Test Prompt", response.getPrompts().get(0).getTitle());
            assertEquals("A test prompt", response.getPrompts().get(0).getDescription());
            assertNull(response.getNextCursor());
        }
    }

    @Test
    void listPrompts_returnsNextCursorWhenMoreItems() {
        // Given
        ScanResponse scanResponse = ScanResponse.builder()
            .items(List.of(
                Map.of("name", AttributeValue.builder().s("prompt1").build())
            ))
            .lastEvaluatedKey(Map.of("name", AttributeValue.builder().s("prompt1").build()))
            .build();
        
        when(dynamoDb.scan(any(ScanRequest.class))).thenReturn(scanResponse);
        when(tokenCodec.encode(any(PageToken.class))).thenReturn("encoded-next-cursor");
        
        Prompt mockPrompt = new Prompt("prompt1");
        
        try (MockedStatic<PromptMapper> mockedMapper = mockStatic(PromptMapper.class)) {
            mockedMapper.when(() -> PromptMapper.fromDynamoDbItem(any())).thenReturn(mockPrompt);
            
            // When
            ListPromptsResponse response = awsPromptManager.listPrompts(new ListPromptsRequest());
            
            // Then
            assertEquals("encoded-next-cursor", response.getNextCursor());
        }
    }

    @Test
    void listPrompts_handlesCursorInRequest() {
        // Given
        ListPromptsRequest request = new ListPromptsRequest();
        request.setCursor("test-cursor");
        
        PageToken mockToken = new PageToken();
        mockToken.putData("last", "start-key");
        when(tokenCodec.decode("test-cursor")).thenReturn(mockToken);
        
        ScanResponse scanResponse = ScanResponse.builder()
            .items(List.of())
            .build();
        
        when(dynamoDb.scan(any(ScanRequest.class))).thenReturn(scanResponse);
        
        // When
        ListPromptsResponse response = awsPromptManager.listPrompts(request);
        
        // Then
        assertNotNull(response);
        assertEquals(0, response.getPrompts().size());
    }

    @Test
    void getPrompt_promptNotFound() {
        GetItemResponse response = GetItemResponse.builder().build();
        when(dynamoDb.getItem(any(GetItemRequest.class))).thenReturn(response);

        GetPromptRequest request = new GetPromptRequest("non-existent", Map.of());

        PromptNotFoundException exception = assertThrows(
            PromptNotFoundException.class,
            () -> awsPromptManager.getPrompt(request)
        );

        assertEquals("non-existent", exception.getPromptName());
    }

    @Test
    void getPrompt_missingRequiredArgument() {
        Map<String, AttributeValue> item = Map.of(
            PromptsConstants.DDB_ATTR_NAME, AttributeValue.builder().s("test-prompt").build(),
            PromptsConstants.DDB_ATTR_ARGUMENTS, AttributeValue.builder().l(
                AttributeValue.builder().m(Map.of(
                    PromptsConstants.DDB_ARG_NAME, AttributeValue.builder().s("required-arg").build(),
                    PromptsConstants.DDB_ARG_REQUIRED, AttributeValue.builder().bool(true).build()
                )).build()
            ).build()
        );

        GetItemResponse response = GetItemResponse.builder().item(item).build();
        when(dynamoDb.getItem(any(GetItemRequest.class))).thenReturn(response);

        Prompt mockPrompt = new Prompt("test-prompt");
        PromptArgument requiredArg = new PromptArgument("required-arg");
        requiredArg.setRequired(true);
        mockPrompt.setArguments(List.of(requiredArg));

        try (MockedStatic<PromptMapper> mockedMapper = mockStatic(PromptMapper.class)) {
            mockedMapper.when(() -> PromptMapper.fromDynamoDbItem(any())).thenReturn(mockPrompt);

            GetPromptRequest request = new GetPromptRequest("test-prompt", Map.of());

            MissingPromptArgumentException exception = assertThrows(
                MissingPromptArgumentException.class,
                () -> awsPromptManager.getPrompt(request)
            );

            assertEquals("required-arg", exception.getArgumentName());
        }
    }

    @Test
    void getPrompt_successfulTextMessage() {
        Map<String, AttributeValue> item = Map.of(
            PromptsConstants.DDB_ATTR_NAME, AttributeValue.builder().s("test-prompt").build(),
            PromptsConstants.DDB_ATTR_DESCRIPTION, AttributeValue.builder().s("Test Description").build(),
            PromptsConstants.DDB_ATTR_MESSAGES, AttributeValue.builder().l(
                AttributeValue.builder().m(Map.of(
                    PromptsConstants.MESSAGE_FIELD_ROLE, AttributeValue.builder().s("user").build(),
                    PromptsConstants.MESSAGE_FIELD_CONTENT_TYPE, AttributeValue.builder().s("text").build(),
                    PromptsConstants.MESSAGE_FIELD_S3_URI, AttributeValue.builder().s("s3://bucket/key").build()
                )).build()
            ).build()
        );

        GetItemResponse response = GetItemResponse.builder().item(item).build();
        when(dynamoDb.getItem(any(GetItemRequest.class))).thenReturn(response);

        Prompt mockPrompt = new Prompt("test-prompt");
        mockPrompt.setDescription("Test Description");
        
        TextPromptContent mockContent = new TextPromptContent("Hello World!");
        
        mockS3Content("Hello {{name}}!");

        try (MockedStatic<PromptMapper> mockedMapper = mockStatic(PromptMapper.class);
             MockedStatic<PromptFormatter> mockedFormatter = mockStatic(PromptFormatter.class)) {
            
            mockedMapper.when(() -> PromptMapper.fromDynamoDbItem(any())).thenReturn(mockPrompt);
            mockedFormatter.when(() -> PromptFormatter.createContentBlock(eq("text"), any(byte[].class), eq(null), any()))
                .thenReturn(mockContent);

            GetPromptRequest request = new GetPromptRequest("test-prompt", Map.of("name", "World"));

            GetPromptResponse result = awsPromptManager.getPrompt(request);

            assertEquals("Test Description", result.getDescription());
            assertEquals(1, result.getMessages().size());
            
            PromptMessage message = result.getMessages().get(0);
            assertEquals(Role.USER, message.getRole());
            assertEquals(mockContent, message.getContent());
        }
    }

    private void mockS3Content(String content) {
        when(s3Client.utilities()).thenReturn(s3Utilities);
        S3Uri s3Uri = mock(S3Uri.class);
        when(s3Uri.bucket()).thenReturn(java.util.Optional.of("bucket"));
        when(s3Uri.key()).thenReturn(java.util.Optional.of("key"));
        when(s3Utilities.parseUri(any(URI.class))).thenReturn(s3Uri);

        ResponseInputStream<GetObjectResponse> responseStream = new ResponseInputStream<>(
            GetObjectResponse.builder().build(),
            new ByteArrayInputStream(content.getBytes(StandardCharsets.UTF_8))
        );
        when(s3Client.getObject(any(GetObjectRequest.class))).thenReturn(responseStream);
    }
}
