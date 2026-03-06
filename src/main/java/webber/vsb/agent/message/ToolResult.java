package webber.vsb.agent.message;

import java.util.Map;

/**
 * ToolResult represents the result of a tool execution.
 * Used to send back to the LLM after tool execution.
 */
public class ToolResult {
    
    private String toolUseId;  // ID of the tool call this result is for
    private String content;    // Result content (text)
    private String type = "tool_result";
    
    public ToolResult() {
    }
    
    public ToolResult(String toolUseId, String content) {
        this.toolUseId = toolUseId;
        this.content = content;
    }
    
    /**
     * Create from Anthropic API response
     */
    @SuppressWarnings("unchecked")
    public static ToolResult fromAnthropicBlock(Map<String, Object> block) {
        ToolResult result = new ToolResult();
        result.toolUseId = (String) block.get("tool_use_id");
        result.content = (String) block.get("content");
        return result;
    }
    
    /**
     * Convert to Anthropic tool_result block format
     */
    public Map<String, Object> toAnthropicBlock() {
        Map<String, Object> block = new java.util.HashMap<String, Object>();
        block.put("type", "tool_result");
        block.put("tool_use_id", toolUseId);
        block.put("content", content);
        return block;
    }
    
    /**
     * Convert to OpenAI format (as content string)
     */
    public String toOpenAIContent() {
        return content;
    }
    
    // Getters and Setters
    public String getToolUseId() { return toolUseId; }
    public void setToolUseId(String toolUseId) { this.toolUseId = toolUseId; }
    
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    
    public String getType() { return type; }
}
