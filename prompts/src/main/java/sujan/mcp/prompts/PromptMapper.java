package sujan.mcp.prompts;

import software.amazon.awssdk.services.dynamodb.model.AttributeValue;
import sujan.mcp.core.metadata.Metadata;
import sujan.mcp.core.metadata.MetadataValue;
import sujan.mcp.core.metadata.MetadataValueType;
import sujan.mcp.core.prompt.Prompt;
import sujan.mcp.core.prompt.PromptArgument;
import sujan.mcp.prompts.constants.PromptsConstants;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Maps DynamoDB items to {@link Prompt} domain objects.
 * Handles conversion of DynamoDB attribute values to core prompt structures.
 */
public class PromptMapper {
    
    /**
     * Converts a DynamoDB item to a Prompt object.
     * 
     * @param item the DynamoDB item map
     * @return the mapped Prompt
     */
    public static Prompt fromDynamoDbItem(Map<String, AttributeValue> item) {
        Prompt prompt = new Prompt(item.get(PromptsConstants.DDB_ATTR_NAME).s());
        
        if (item.containsKey(PromptsConstants.DDB_ATTR_TITLE)) {
            prompt.setTitle(item.get(PromptsConstants.DDB_ATTR_TITLE).s());
        }
        if (item.containsKey(PromptsConstants.DDB_ATTR_DESCRIPTION)) {
            prompt.setDescription(item.get(PromptsConstants.DDB_ATTR_DESCRIPTION).s());
        }
        if (item.containsKey(PromptsConstants.DDB_ATTR_ARGUMENTS)) {
            prompt.setArguments(mapArguments(item.get(PromptsConstants.DDB_ATTR_ARGUMENTS).l()));
        }
        if (item.containsKey(PromptsConstants.DDB_ATTR_METADATA)) {
            prompt.setMetadata(mapMetadata(item.get(PromptsConstants.DDB_ATTR_METADATA).m()));
        }
        
        return prompt;
    }
    
    /**
     * Maps DynamoDB argument list to PromptArgument objects.
     * 
     * @param argumentsList the DynamoDB list of arguments
     * @return list of PromptArgument objects
     */
    private static List<PromptArgument> mapArguments(List<AttributeValue> argumentsList) {
        List<PromptArgument> arguments = new ArrayList<>();
        
        for (AttributeValue argValue : argumentsList) {
            Map<String, AttributeValue> argMap = argValue.m();
            PromptArgument arg = new PromptArgument(argMap.get(PromptsConstants.DDB_ARG_NAME).s());
            
            if (argMap.containsKey(PromptsConstants.DDB_ARG_TITLE)) {
                arg.setTitle(argMap.get(PromptsConstants.DDB_ARG_TITLE).s());
            }
            if (argMap.containsKey(PromptsConstants.DDB_ARG_DESCRIPTION)) {
                arg.setDescription(argMap.get(PromptsConstants.DDB_ARG_DESCRIPTION).s());
            }
            if (argMap.containsKey(PromptsConstants.DDB_ARG_REQUIRED)) {
                arg.setRequired(argMap.get(PromptsConstants.DDB_ARG_REQUIRED).bool());
            }
            
            arguments.add(arg);
        }
        
        return arguments;
    }
    
    /**
     * Maps DynamoDB metadata map to Metadata object.
     * 
     * @param metaMap the DynamoDB metadata map
     * @return Metadata object
     */
    private static Metadata mapMetadata(Map<String, AttributeValue> metaMap) {
        Metadata metadata = new Metadata();
        
        for (Map.Entry<String, AttributeValue> entry : metaMap.entrySet()) {
            MetadataValue value = new MetadataValue(MetadataValueType.STRING, entry.getValue().s());
            metadata.put(entry.getKey(), value);
        }
        
        return metadata;
    }
}
