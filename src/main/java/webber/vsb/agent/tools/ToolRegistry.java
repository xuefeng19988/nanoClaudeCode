package webber.vsb.agent.tools;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import webber.vsb.agent.skills.SkillDefinition;
import webber.vsb.agent.skills.SkillManager;

/**
 * Tool Registry - manages all available tools.
 * Provides dispatch map for tool name -> handler lookup.
 */
public class ToolRegistry {
    
    private final Map<String, Tool> tools = new HashMap<String, Tool>();
    
    public ToolRegistry() {
        // Register default tools
        register(new BashTool());
        register(new ReadFileTool());
        register(new WriteFileTool());
        register(new EditFileTool());
        register(new EmailTool());
        registerCustomSkills();
    }
    
    /**
     * Register a tool
     */
    public void register(Tool tool) {
        if (tool != null && tool.getName() != null) {
            tools.put(tool.getName(), tool);
        }
    }
    
    /**
     * Unregister a tool
     */
    public void unregister(String toolName) {
        if (toolName != null) {
            tools.remove(toolName);
        }
    }
    
    /**
     * Get tool by name
     */
    public Tool get(String toolName) {
        return tools.get(toolName);
    }
    
    /**
     * Check if tool exists
     */
    public boolean has(String toolName) {
        return tools.containsKey(toolName);
    }
    
    /**
     * Get all tools as list (for API)
     */
    public List<Map<String, Object>> getToolsAsList() {
        List<Map<String, Object>> result = new ArrayList<Map<String, Object>>();
        for (Tool tool : tools.values()) {
            Map<String, Object> toolSpec = new HashMap<String, Object>();
            toolSpec.put("name", tool.getName());
            toolSpec.put("description", tool.getDescription());
            toolSpec.put("input_schema", tool.getInputSchema());
            result.add(toolSpec);
        }
        return result;
    }
    
    /**
     * Execute a tool by name
     */
    public String execute(String toolName, Map<String, Object> input) {
        Tool tool = get(toolName);
        if (tool == null) {
            return "Error: Unknown tool: " + toolName;
        }
        try {
            return tool.execute(input);
        } catch (Exception e) {
            return "Error executing " + toolName + ": " + e.getMessage();
        }
    }

    public void registerCustomSkills() {
        SkillManager manager = SkillManager.getInstance();
        for (SkillDefinition skill : manager.list()) {
            if (skill != null && skill.getName() != null && !skill.getName().trim().isEmpty() && skill.isEnabled()) {
                register(new CustomSkillTool(skill));
            }
        }
    }

    public void refreshCustomSkills() {
        SkillManager manager = SkillManager.getInstance();
        for (SkillDefinition skill : manager.list()) {
            if (skill != null && skill.getName() != null) {
                tools.remove(skill.getName());
            }
        }
        registerCustomSkills();
    }
    
    /**
     * Get tool count
     */
    public int count() {
        return tools.size();
    }
}
