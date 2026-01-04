package sujan.mcp.prompts;

import lombok.extern.slf4j.Slf4j;
import software.amazon.awssdk.core.ResponseInputStream;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;
import software.amazon.awssdk.services.dynamodb.model.GetItemRequest;
import software.amazon.awssdk.services.dynamodb.model.GetItemResponse;
import software.amazon.awssdk.services.dynamodb.model.ScanRequest;
import software.amazon.awssdk.services.dynamodb.model.ScanResponse;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3Uri;
import software.amazon.awssdk.services.s3.S3Utilities;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectResponse;
import sujan.mcp.core.BackendException;
import sujan.mcp.core.BadDataException;
import sujan.mcp.core.Role;
import sujan.mcp.core.constants.PromptConstants;
import sujan.mcp.core.pagination.BadTokenException;
import sujan.mcp.core.pagination.PageToken;
import sujan.mcp.core.pagination.PageTokenCodec;
import sujan.mcp.core.prompt.GetPromptRequest;
import sujan.mcp.core.prompt.GetPromptResponse;
import sujan.mcp.core.prompt.ListPromptsRequest;
import sujan.mcp.core.prompt.ListPromptsResponse;
import sujan.mcp.core.prompt.MissingPromptArgumentException;
import sujan.mcp.core.prompt.Prompt;
import sujan.mcp.core.prompt.PromptArgument;
import sujan.mcp.core.prompt.PromptContentBlock;
import sujan.mcp.core.prompt.PromptManager;
import sujan.mcp.core.prompt.PromptMessage;
import sujan.mcp.core.prompt.PromptNotFoundException;
import sujan.mcp.prompts.constants.PromptsConstants;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * AWS-backed implementation of {@link PromptManager}.
 * Stores prompt metadata in DynamoDB and content in S3.
 */
@Slf4j
public class AWSPromptManager implements PromptManager {
    private final DynamoDbClient dynamoDb;
    private final S3Client s3Client;
    private final String tableName;
    private final PageTokenCodec tokenCodec;

    /**
     * Constructs a new AWS prompt manager.
     *
     * @param dynamoDb   the DynamoDB client for metadata operations
     * @param s3Client   the S3 client for content retrieval
     * @param tokenCodec the codec for pagination tokens
     * @param tableName  the DynamoDB table name
     */
    public AWSPromptManager(DynamoDbClient dynamoDb, S3Client s3Client, PageTokenCodec tokenCodec, String tableName) {
        this.dynamoDb = dynamoDb;
        this.s3Client = s3Client;
        this.tableName = tableName;
        this.tokenCodec = tokenCodec;
    }

    @Override
    public ListPromptsResponse listPrompts(ListPromptsRequest request) {
        log.info("Received {}", request);
        ScanRequest.Builder scanBuilder = ScanRequest.builder().tableName(tableName);
        
        if (request.getCursor() != null) {
            String exclusiveStartKey = decodeToken(request.getCursor());
            scanBuilder.exclusiveStartKey(Map.of(PromptsConstants.DDB_ATTR_NAME, AttributeValue.builder().s(exclusiveStartKey).build()));
        }

        ScanRequest scanRequest = scanBuilder.build();
        log.info("Running DynamoDB.Scan with {}", scanRequest);
        ScanResponse scanResponse = dynamoDb.scan(scanBuilder.build());
        log.info("Received response from DynamoDB.Scan with {}", scanResponse);

        List<Prompt> prompts = new ArrayList<>();
        for (Map<String, AttributeValue> item : scanResponse.items()) {
            prompts.add(PromptMapper.fromDynamoDbItem(item));
        }

        ListPromptsResponse result = new ListPromptsResponse(prompts);
        
        if (scanResponse.lastEvaluatedKey() != null && !scanResponse.lastEvaluatedKey().isEmpty()) {
            String lastEvaluatedKey = scanResponse.lastEvaluatedKey().get(PromptsConstants.DDB_ATTR_NAME).s();
            result.setNextCursor(encodeToken(lastEvaluatedKey));
        }

        log.info("Returning {}", result);
        return result;
    }
    
    /**
     * Decodes a pagination cursor to extract the exclusive start key.
     * 
     * @param cursor the encoded cursor
     * @return the exclusive start key
     * @throws BadTokenException if cursor is invalid
     */
    private String decodeToken(String cursor) {
        PageToken pageToken = tokenCodec.decode(cursor);
        String exclusiveStartKey = pageToken.getData(PromptsConstants.TOKEN_DATA_LAST);
        if (exclusiveStartKey == null || exclusiveStartKey.isEmpty()) {
            throw new BadTokenException("Missing required 'last' attribute in pagination token");
        }
        return exclusiveStartKey;
    }
    
    @Override
    public GetPromptResponse getPrompt(GetPromptRequest request) {
        log.info("Received {}", request);
        GetItemRequest getItemRequest = GetItemRequest.builder()
                .tableName(tableName)
                .key(Map.of(PromptsConstants.DDB_ATTR_NAME, AttributeValue.builder().s(request.getName()).build()))
                .build();

        log.info("Running DynamoDB.GetItem with {}", getItemRequest);
        GetItemResponse dynamoDbResponse = dynamoDb.getItem(getItemRequest);
        log.info("Received response from DynamoDB.GetItem with {}", dynamoDbResponse);

        if (!dynamoDbResponse.hasItem()) {
            throw new PromptNotFoundException(request.getName());
        }

        Map<String, AttributeValue> item = dynamoDbResponse.item();
        Prompt prompt = PromptMapper.fromDynamoDbItem(item);
        
        // Validate required arguments
        validateArguments(prompt, request.getArguments());
        
        // Extract messages array from DynamoDB
        List<PromptMessage> messages = new ArrayList<>();
        AttributeValue messagesAttr = item.get(PromptsConstants.DDB_ATTR_MESSAGES);
        if (messagesAttr != null && messagesAttr.l() != null) {
            for (AttributeValue messageAttr : messagesAttr.l()) {
                Map<String, AttributeValue> msgMap = messageAttr.m();
                
                AttributeValue roleAttr = msgMap.get(PromptsConstants.MESSAGE_FIELD_ROLE);
                if (roleAttr == null || roleAttr.s() == null || roleAttr.s().isEmpty()) {
                    throw new BadDataException("Missing required field 'role' in message");
                }
                String role = roleAttr.s();
                
                AttributeValue contentTypeAttr = msgMap.get(PromptsConstants.MESSAGE_FIELD_CONTENT_TYPE);
                if (contentTypeAttr == null || contentTypeAttr.s() == null || contentTypeAttr.s().isEmpty()) {
                    throw new BadDataException("Missing required field 'contentType' in message");
                }
                String contentType = contentTypeAttr.s();
                
                AttributeValue s3URIAttr = msgMap.get(PromptsConstants.MESSAGE_FIELD_S3_URI);
                if (s3URIAttr == null || s3URIAttr.s() == null || s3URIAttr.s().isEmpty()) {
                    throw new BadDataException("Missing required field 's3URI' in message");
                }
                String s3URI = s3URIAttr.s();
                
                String mimeType = msgMap.containsKey(PromptConstants.PROMPT_CONTENT_FIELD_MIME_TYPE) ? 
                    msgMap.get(PromptConstants.PROMPT_CONTENT_FIELD_MIME_TYPE).s() : null;
                
                byte[] content = getS3ContentFromUri(s3URI);
                PromptContentBlock contentBlock = PromptFormatter.createContentBlock(
                    contentType, content, mimeType, request.getArguments()
                );
                
                Role roleEnum;
                try {
                    roleEnum = Role.valueOf(role.toUpperCase());
                } catch (IllegalArgumentException e) {
                    throw new BadDataException("Invalid role value: " + role);
                }
                messages.add(new PromptMessage(roleEnum, contentBlock));
            }
        }
        
        GetPromptResponse result = new GetPromptResponse(messages);
        result.setDescription(prompt.getDescription());
        log.info("Returning {}", result);
        return result;
    }
    
    /**
     * Retrieves content from S3 using the provided URI.
     * 
     * @param s3URI the S3 URI
     * @return the content bytes
     * @throws BadDataException if URI is malformed or missing required fields
     * @throws BackendException if S3 read fails
     */
    private byte[] getS3ContentFromUri(String s3URI) {
        S3Utilities s3Utilities = s3Client.utilities();
        S3Uri parsedS3URI = null;
        try {
            parsedS3URI = s3Utilities.parseUri(URI.create(s3URI));
        } catch (Exception e) {
            throw new BadDataException("Error while parsing S3 URI: " + s3URI);
        }

        String bucket = parsedS3URI.bucket().orElse(null);
        String key = parsedS3URI.key().orElse(null);

        if (bucket == null || bucket.isEmpty()) {
            throw new BadDataException("Missing required 'bucket' in s3URI");
        }
        if (key == null || key.isEmpty()) {
            throw new BadDataException("Missing required 'key' in s3URI");
        }
        
        GetObjectRequest getObjectRequest = GetObjectRequest.builder()
                .bucket(bucket)
                .key(key)
                .build();

        log.info("Running S3.GetObject with {}", getObjectRequest);
        try (ResponseInputStream<GetObjectResponse> s3Object = s3Client.getObject(getObjectRequest)) {
            log.info("Received response from S3.GetObject with {}", s3Object.response());
            return s3Object.readAllBytes();
        } catch (Exception e) {
            throw new BackendException("Failed to read S3 content from: " + s3URI, e);
        }
    }
    
    /**
     * Validates that all required arguments are provided.
     * 
     * @param prompt the prompt with argument definitions
     * @param providedArgs the provided argument values
     * @throws MissingPromptArgumentException if a required argument is missing
     */
    private void validateArguments(Prompt prompt, Map<String, String> providedArgs) {
        if (prompt.getArguments() == null) return;
        
        for (PromptArgument arg : prompt.getArguments()) {
            if (arg.isRequired() && (providedArgs == null || !providedArgs.containsKey(arg.getName()))) {
                throw new MissingPromptArgumentException(arg.getName());
            }
        }
    }
    
    /**
     * Encodes the exclusive start key into a pagination cursor.
     * 
     * @param exclusiveStartKey the key to encode
     * @return the encoded cursor
     */
    private String encodeToken(String exclusiveStartKey) {
        PageToken nextPageToken = new PageToken();
        nextPageToken.putData(PromptsConstants.TOKEN_DATA_LAST, exclusiveStartKey);
        return tokenCodec.encode(nextPageToken);
    }
}
