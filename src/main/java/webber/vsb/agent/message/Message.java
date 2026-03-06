package webber.vsb.agent.message;

import java.util.ArrayList;
import java.util.List;

/**
 * Message class representing a chat message.
 * Used for both user and assistant messages.
 */
public class Message {
    
    private String role;       // "user", "assistant", "system"
    private String content;    // Text content
    private List<ToolUse> toolCalls;    // Tool calls from assistant
    private List<ToolResult> toolResults; // Tool results for assistant
    private String id;         // Message ID
    
    public Message() {
    }
    
    public Message(String role, String content) {
        this.role = role;
        this.content = content;
    }
    
    /**
     * Create a user message
     */
    public static Message user(String content) {
        return new Message("user", content);
    }
    
    /**
     * Create an assistant message
     */
    public static Message assistant(String content) {
        return new Message("assistant", content);
    }
    
    /**
     * Create a system message
     */
    public static Message system(String content) {
        return new Message("system", content);
    }
    
    /**
     * Convert to Anthropic API format
     */
    public Object toAnthropicFormat() {
        // If has tool calls, return as tool use format
        if (toolCalls != null && !toolCalls.isEmpty()) {
            List<Object> blocks = new ArrayList<Object>();
            // Add content text if present
            if (content != null && !content.isEmpty()) {
                blocks.add(new ContentBlock("text", content));
            }
            // Add tool calls
            for (ToolUse toolCall : toolCalls) {
                blocks.add(toolCall.toAnthropicBlock());
            }
            return blocks;
        }
        // If has tool results, return as tool result format
        if (toolResults != null && !toolResults.isEmpty()) {
            List<Object> blocks = new ArrayList<Object>();
            for (ToolResult result : toolResults) {
                blocks.add(result.toAnthropicBlock());
            }
            return blocks;
        }
        // Simple text message
        return content;
    }
    
    /**
     * Convert to OpenAI API format
     */
    public Object toOpenAIFormat() {
        // For OpenAI, it's simpler - just return content
        if (toolCalls != null && !toolCalls.isEmpty()) {
            // OpenAI uses function_call in different format
            return content;
        }
        return content;
    }
    
    // Getters and Setters
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    
    public List<ToolUse> getToolCalls() { return toolCalls; }
    public void setToolCalls(List<ToolUse> toolCalls) { this.toolCalls = toolCalls; }
    
    public List<ToolResult> getToolResults() { return toolResults; }
    public void setToolResults(List<ToolResult> toolResults) { this.toolResults = toolResults; }
    
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    
    /**
     * Simple content block for Anthropic API
     */
    public static class ContentBlock {
        private String type;
        private String text;
        
        public ContentBlock(String type, String text) {
            this.type = type;
            this.text = text;
        }
        
        public String getType() { return type; }
        public String getText() { return text; }
    }
}
