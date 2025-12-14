package sujan.mcp.prompts;

import org.junit.jupiter.api.Test;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;
import sujan.mcp.core.metadata.Metadata;
import sujan.mcp.core.prompt.Prompt;
import sujan.mcp.core.prompt.PromptArgument;
import sujan.mcp.prompts.constants.PromptsConstants;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class PromptMapperTest {

    @Test
    void fromDynamoDbItem_withNameOnly() {
        Map<String, AttributeValue> item = Map.of(
            PromptsConstants.DDB_ATTR_NAME, AttributeValue.builder().s("test-prompt").build()
        );

        Prompt result = PromptMapper.fromDynamoDbItem(item);

        assertEquals("test-prompt", result.getName());
        assertNull(result.getTitle());
        assertNull(result.getDescription());
        assertNull(result.getArguments());
        assertNull(result.getMetadata());
    }

    @Test
    void fromDynamoDbItem_withAllFields() {
        Map<String, AttributeValue> item = Map.of(
            PromptsConstants.DDB_ATTR_NAME, AttributeValue.builder().s("test-prompt").build(),
            PromptsConstants.DDB_ATTR_TITLE, AttributeValue.builder().s("Test Title").build(),
            PromptsConstants.DDB_ATTR_DESCRIPTION, AttributeValue.builder().s("Test Description").build(),
            PromptsConstants.DDB_ATTR_ARGUMENTS, AttributeValue.builder().l(
                AttributeValue.builder().m(Map.of(
                    PromptsConstants.DDB_ARG_NAME, AttributeValue.builder().s("arg1").build(),
                    PromptsConstants.DDB_ARG_REQUIRED, AttributeValue.builder().bool(true).build()
                )).build()
            ).build(),
            PromptsConstants.DDB_ATTR_METADATA, AttributeValue.builder().m(Map.of(
                "key1", AttributeValue.builder().s("value1").build()
            )).build()
        );

        Prompt result = PromptMapper.fromDynamoDbItem(item);

        assertEquals("test-prompt", result.getName());
        assertEquals("Test Title", result.getTitle());
        assertEquals("Test Description", result.getDescription());
        assertEquals(1, result.getArguments().size());
        assertEquals("arg1", result.getArguments().get(0).getName());
        assertTrue(result.getArguments().get(0).isRequired());
        assertEquals("value1", result.getMetadata().get("key1").getStringValue());
    }

    @Test
    void fromDynamoDbItem_withCompleteArgument() {
        Map<String, AttributeValue> item = Map.of(
            PromptsConstants.DDB_ATTR_NAME, AttributeValue.builder().s("test-prompt").build(),
            PromptsConstants.DDB_ATTR_ARGUMENTS, AttributeValue.builder().l(
                AttributeValue.builder().m(Map.of(
                    PromptsConstants.DDB_ARG_NAME, AttributeValue.builder().s("arg1").build(),
                    PromptsConstants.DDB_ARG_TITLE, AttributeValue.builder().s("Arg Title").build(),
                    PromptsConstants.DDB_ARG_DESCRIPTION, AttributeValue.builder().s("Arg Description").build(),
                    PromptsConstants.DDB_ARG_REQUIRED, AttributeValue.builder().bool(false).build()
                )).build()
            ).build()
        );

        Prompt result = PromptMapper.fromDynamoDbItem(item);

        PromptArgument arg = result.getArguments().get(0);
        assertEquals("arg1", arg.getName());
        assertEquals("Arg Title", arg.getTitle());
        assertEquals("Arg Description", arg.getDescription());
        assertFalse(arg.isRequired());
    }

    @Test
    void fromDynamoDbItem_withMultipleArguments() {
        Map<String, AttributeValue> item = Map.of(
            PromptsConstants.DDB_ATTR_NAME, AttributeValue.builder().s("test-prompt").build(),
            PromptsConstants.DDB_ATTR_ARGUMENTS, AttributeValue.builder().l(
                AttributeValue.builder().m(Map.of(
                    PromptsConstants.DDB_ARG_NAME, AttributeValue.builder().s("arg1").build()
                )).build(),
                AttributeValue.builder().m(Map.of(
                    PromptsConstants.DDB_ARG_NAME, AttributeValue.builder().s("arg2").build()
                )).build()
            ).build()
        );

        Prompt result = PromptMapper.fromDynamoDbItem(item);

        assertEquals(2, result.getArguments().size());
        assertEquals("arg1", result.getArguments().get(0).getName());
        assertEquals("arg2", result.getArguments().get(1).getName());
    }

    @Test
    void fromDynamoDbItem_withMultipleMetadata() {
        Map<String, AttributeValue> item = Map.of(
            PromptsConstants.DDB_ATTR_NAME, AttributeValue.builder().s("test-prompt").build(),
            PromptsConstants.DDB_ATTR_METADATA, AttributeValue.builder().m(Map.of(
                "key1", AttributeValue.builder().s("value1").build(),
                "key2", AttributeValue.builder().s("value2").build()
            )).build()
        );

        Prompt result = PromptMapper.fromDynamoDbItem(item);

        Metadata metadata = result.getMetadata();
        assertEquals("value1", metadata.get("key1").getStringValue());
        assertEquals("value2", metadata.get("key2").getStringValue());
    }
}
