package webber.vsb.agent.client;

import webber.vsb.agent.message.Message;
import webber.vsb.agent.message.ToolUse;
import java.util.List;
import java.util.Map;

/**
 * Abstract LLM Client interface.
 * Implemented by Anthropic and OpenAI compatible clients.
 */
public interface LLMClient {
    
    /**
     * Send a message to the LLM and get response.
     * 
     * @param messages List of conversation messages
     * @param tools List of available tools (can be null)
     * @param system System prompt
     * @param model Model ID
     * @param maxTokens Max tokens to generate
     * @return Response containing text and/or tool calls
     */
    LLMResponse chat(List<Message> messages, List<Map<String, Object>> tools, 
                     String system, String model, int maxTokens);
    
    /**
     * Response from LLM
     */
    public static class LLMResponse {
        private String content;
        private String stopReason;
        private List<ToolUse> toolCalls;
        private String rawResponse;
        
        // Token usage
        private int promptTokens;
        private int completionTokens;
        private int totalTokens;
        
        public LLMResponse() {
        }
        
        public LLMResponse(String content, String stopReason) {
            this.content = content;
            this.stopReason = stopReason;
        }
        
        // Getters and Setters
        public String getContent() { return content; }
        public void setContent(String content) { this.content = content; }
        
        public String getStopReason() { return stopReason; }
        public void setStopReason(String stopReason) { this.stopReason = stopReason; }
        
        public List<ToolUse> getToolCalls() { return toolCalls; }
        public void setToolCalls(List<ToolUse> toolCalls) { this.toolCalls = toolCalls; }
        
        public String getRawResponse() { return rawResponse; }
        public void setRawResponse(String rawResponse) { this.rawResponse = rawResponse; }
        
        public boolean hasToolCalls() {
            return toolCalls != null && !toolCalls.isEmpty();
        }
        
        public boolean isToolUse() {
            return "tool_use".equals(stopReason);
        }
        
        // Token getters and setters
        public int getPromptTokens() { return promptTokens; }
        public void setPromptTokens(int promptTokens) { this.promptTokens = promptTokens; }
        
        public int getCompletionTokens() { return completionTokens; }
        public void setCompletionTokens(int completionTokens) { this.completionTokens = completionTokens; }
        
        public int getTotalTokens() { return totalTokens; }
        public void setTotalTokens(int totalTokens) { this.totalTokens = totalTokens; }
    }
}
