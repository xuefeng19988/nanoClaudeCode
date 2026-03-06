package webber.vsb.agent.message;

import java.util.Map;

/**
 * ToolUse represents a tool call request from the LLM.
 * Corresponds to Anthropic's tool_use block.
 */
public class ToolUse {
    
    private String id;        // Unique ID for this tool call
    private String name;      // Tool name
    private Map<String, Object> input;  // Tool input parameters
    private String type = "tool_use";
    
    public ToolUse() {
    }
    
    public ToolUse(String id, String name, Map<String, Object> input) {
        this.id = id;
        this.name = name;
        this.input = input;
    }
    
    /**
     * Create from Anthropic API response
     */
    @SuppressWarnings("unchecked")
    public static ToolUse fromAnthropicBlock(Map<String, Object> block) {
        ToolUse toolUse = new ToolUse();
        toolUse.id = (String) block.get("id");
        toolUse.name = (String) block.get("name");
        toolUse.input = (Map<String, Object>) block.get("input");
        return toolUse;
    }
    
    /**
     * Convert to Anthropic tool_use block format
     */
    public Map<String, Object> toAnthropicBlock() {
        Map<String, Object> block = new java.util.HashMap<String, Object>();
        block.put("type", "tool_use");
        block.put("id", id);
        block.put("name", name);
        block.put("input", input);
        return block;
    }
    
    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public Map<String, Object> getInput() { return input; }
    public void setInput(Map<String, Object> input) { this.input = input; }
    
    public String getType() { return type; }
    
    /**
     * Get input value by key
     */
    public Object getInputValue(String key) {
        return input != null ? input.get(key) : null;
    }
    
    /**
     * Get input value as string
     */
    public String getInputString(String key) {
        Object value = getInputValue(key);
        return value != null ? value.toString() : null;
    }
}
