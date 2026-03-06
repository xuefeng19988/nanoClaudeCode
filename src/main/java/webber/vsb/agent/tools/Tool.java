package webber.vsb.agent.tools;

import java.util.Map;

/**
 * Base interface for all tools that the agent can use.
 */
public interface Tool {
    
    /**
     * Get the tool name (used in dispatch)
     */
    String getName();
    
    /**
     * Get the tool description (shown to LLM)
     */
    String getDescription();
    
    /**
     * Get the input schema (JSON Schema format for Anthropic, function spec for OpenAI)
     */
    Map<String, Object> getInputSchema();
    
    /**
     * Execute the tool with given input
     * 
     * @param input Tool input parameters
     * @return Tool execution result
     */
    String execute(Map<String, Object> input);
}
