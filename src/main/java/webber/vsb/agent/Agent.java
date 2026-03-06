package webber.vsb.agent;

import webber.vsb.agent.client.AnthropicClient;
import webber.vsb.agent.client.LLMClient;
import webber.vsb.agent.client.OpenAIClient;
import webber.vsb.agent.config.Config;
import webber.vsb.agent.message.Message;
import webber.vsb.agent.message.ToolResult;
import webber.vsb.agent.message.ToolUse;
import webber.vsb.agent.skills.SkillManager;
import webber.vsb.agent.tools.ToolRegistry;
import webber.vsb.agent.util.Logger;
import webber.vsb.agent.util.ProjectMemory;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Agent - The core agent loop.
 * 
 * This implements the fundamental agent pattern:
 * 
 *     while stop_reason == "tool_use":
 *         response = LLM(messages, tools)
 *         execute tools
 *         append results
 * 
 * Each iteration, the agent calls the LLM with current messages and available tools.
 * If the LLM decides to use a tool, we execute it and feed the result back.
 * This loops until the LLM returns text (not tool_use).
 */
public class Agent {
    
    private final LLMClient client;
    private final ToolRegistry toolRegistry;
    private final Config config;
    private final ProjectMemory projectMemory;
    
    private List<Message> messages;
    private String sessionId;
    private List<String> lastToolOutputs;
    private List<String> lastUsedSkills;
    
    public Agent() {
        this.config = Config.getInstance();
        this.projectMemory = new ProjectMemory();
        
        // Choose client based on base URL
        if (config.isAnthropic()) {
            this.client = new AnthropicClient();
        } else {
            this.client = new OpenAIClient();
        }
        
        this.toolRegistry = new ToolRegistry();
        this.messages = new ArrayList<Message>();
    }
    
    /**
     * Create agent with custom client (for testing)
     */
    public Agent(LLMClient client) {
        this.config = Config.getInstance();
        this.projectMemory = new ProjectMemory();
        this.client = client;
        this.toolRegistry = new ToolRegistry();
        this.messages = new ArrayList<Message>();
    }
    
    /**
     * Send a message and get response.
     * This is the main entry point for the agent.
     * 
     * @param userMessage The message from the user
     * @return The agent's response (text or tool results)
     */
    public String chat(String userMessage) {
        // Add user message
        messages.add(Message.user(userMessage));
        lastToolOutputs = new ArrayList<String>();
        lastUsedSkills = new ArrayList<String>();
        
        // Run the agent loop
        runAgentLoop();
        
        // Get the last assistant message
        String response = "";
        for (int i = messages.size() - 1; i >= 0; i--) {
            Message msg = messages.get(i);
            if ("assistant".equals(msg.getRole())) {
                if (msg.getToolCalls() != null && !msg.getToolCalls().isEmpty()) {
                    // Has tool calls - return as formatted string
                    response = formatToolCalls(msg.getToolCalls());
                } else {
                    response = msg.getContent() != null ? msg.getContent() : "";
                }
                break;
            }
        }
        
        if (lastToolOutputs != null && !lastToolOutputs.isEmpty()) {
            StringBuilder sb = new StringBuilder();
            sb.append("<tool_output>\n");
            for (int i = 0; i < lastToolOutputs.size(); i++) {
                if (i > 0) {
                    sb.append("\n\n");
                }
                sb.append(lastToolOutputs.get(i));
            }
            sb.append("\n</tool_output>\n");
            response = sb.toString() + response;
        }
        
        return response;
    }

    public List<String> getLastUsedSkills() {
        return lastUsedSkills;
    }

    public void refreshSkills() {
        toolRegistry.refreshCustomSkills();
    }
    
    /**
     * Run the agent loop until LLM returns text (not tool use)
     */
    private void runAgentLoop() {
        while (true) {
            // Prepare tools list
            List<Map<String, Object>> tools = toolRegistry.getToolsAsList();
            
            // Build system prompt with project memory
            String systemPrompt = config.getSystemPrompt() + projectMemory.getSystemPromptAddition();
            
            // Call LLM
            LLMClient.LLMResponse response = client.chat(
                    messages,
                    tools,
                    systemPrompt,
                    config.getModel(),
                    config.getMaxTokens()
            );
            
            // Add assistant message to conversation
            Message assistantMsg = new Message();
            assistantMsg.setRole("assistant");
            assistantMsg.setContent(response.getContent());
            
            if (response.getToolCalls() != null && !response.getToolCalls().isEmpty()) {
                assistantMsg.setToolCalls(response.getToolCalls());
            }
            
            messages.add(assistantMsg);
            
            // Check if we need to execute tools
            if (!response.isToolUse()) {
                // No tool calls - we're done
                return;
            }
            
            // Execute tools and collect results
            List<ToolResult> toolResults = new ArrayList<ToolResult>();
            
            for (ToolUse toolCall : response.getToolCalls()) {
                String toolName = toolCall.getName();
                Map<String, Object> toolInput = toolCall.getInput();
                if (SkillManager.getInstance().hasSkillName(toolName)) {
                    if (lastUsedSkills != null && !lastUsedSkills.contains(toolName)) {
                        lastUsedSkills.add(toolName);
                    }
                }
                
                // Print tool call for debugging
                System.out.println("\033[33m$ " + toolName + "\033[0m");
                
                // Log tool execution
                long toolStartTime = System.currentTimeMillis();
                
                // Execute tool
                String result = toolRegistry.execute(toolName, toolInput);
                
                long toolDuration = System.currentTimeMillis() - toolStartTime;
                
                // Log to file
                Logger.getInstance().logTool(toolName, toolInput.toString(), result, toolDuration);
                
                // Print result (truncated)
                String displayResult = result.length() > 200 ? result.substring(0, 200) + "..." : result;
                System.out.println(displayResult);
                
                // Create tool result
                ToolResult toolResult = new ToolResult(toolCall.getId(), result);
                toolResults.add(toolResult);
                
                if (lastToolOutputs != null) {
                    StringBuilder toolText = new StringBuilder();
                    toolText.append("[").append(toolName).append("]\n");
                    String inputText = "";
                    if (toolInput != null) {
                        Object command = toolInput.get("command");
                        if (command != null) {
                            inputText = command.toString();
                        } else {
                            inputText = toolInput.toString();
                        }
                    }
                    if (!inputText.isEmpty()) {
                        toolText.append("命令: ").append(inputText).append("\n");
                    }
                    toolText.append("输出:\n").append(result);
                    lastToolOutputs.add(toolText.toString());
                }
            }
            
            // Add tool results to conversation
            Message toolResultMsg = new Message();
            toolResultMsg.setRole("user");
            toolResultMsg.setToolResults(toolResults);
            messages.add(toolResultMsg);
            
            // Loop continues - will call LLM again with tool results
        }
    }
    
    /**
     * Format tool calls for display
     */
    private String formatToolCalls(List<ToolUse> toolCalls) {
        StringBuilder sb = new StringBuilder();
        sb.append("Tool calls requested:\n");
        for (ToolUse tc : toolCalls) {
            sb.append("- ").append(tc.getName()).append(": ");
            if (tc.getInput() != null) {
                sb.append(tc.getInput().toString());
            }
            sb.append("\n");
        }
        return sb.toString();
    }
    
    /**
     * Reset the conversation
     */
    public void reset() {
        messages.clear();
    }
    
    /**
     * Get current conversation history
     */
    public List<Message> getMessages() {
        return new ArrayList<Message>(messages);
    }
    
    /**
     * Set session ID
     */
    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }
    
    /**
     * Get session ID
     */
    public String getSessionId() {
        return sessionId;
    }
    
    /**
     * Get tool registry (for adding custom tools)
     */
    public ToolRegistry getToolRegistry() {
        return toolRegistry;
    }
    
    /**
     * Get config
     */
    public Config getConfig() {
        return config;
    }
}
