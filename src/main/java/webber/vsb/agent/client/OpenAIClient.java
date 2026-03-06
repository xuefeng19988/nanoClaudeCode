package webber.vsb.agent.client;

import webber.vsb.agent.config.Config;
import webber.vsb.agent.message.Message;
import webber.vsb.agent.message.ToolResult;
import webber.vsb.agent.message.ToolUse;
import webber.vsb.agent.util.Logger;
import webber.vsb.agent.util.TokenTracker;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Proxy;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * OpenAI compatible API client implementation.
 * Supports any OpenAI-compatible API (OpenAI, DeepSeek, GLM, local models, etc.)
 */
public class OpenAIClient implements LLMClient {
    
    private static final MediaType JSON = MediaType.parse("application/json; charset=utf-8");
    private final OkHttpClient client;
    private final ObjectMapper mapper;
    private final Config config;
    private final Logger logger;
    private final TokenTracker tokenTracker;
    
    public OpenAIClient() {
        this.config = Config.getInstance();
        this.mapper = new ObjectMapper();
        this.logger = Logger.getInstance();
        this.tokenTracker = TokenTracker.getInstance();
        
        // Build OkHttpClient with proxy support
        OkHttpClient.Builder builder = new OkHttpClient.Builder()
                .connectTimeout(config.getTimeout(), TimeUnit.SECONDS)
                .readTimeout(config.getTimeout(), TimeUnit.SECONDS)
                .writeTimeout(config.getTimeout(), TimeUnit.SECONDS);
        
        // Configure proxy
        if (config.hasProxy()) {
            Proxy proxy = new Proxy(Proxy.Type.HTTP, 
                    new InetSocketAddress(config.getProxyHost(), config.getProxyPort()));
            builder.proxy(proxy);
        }
        
        this.client = builder.build();
    }
    
    @Override
    public LLMResponse chat(List<Message> messages, List<Map<String, Object>> tools,
                            String system, String model, int maxTokens) {
        long startTime = System.currentTimeMillis();
        try {
            // Build request body
            Map<String, Object> requestBody = new HashMap<String, Object>();
            requestBody.put("model", model);
            requestBody.put("max_tokens", maxTokens);
            
            // Add system message (OpenAI uses special "system" role)
            List<Map<String, Object>> openaiMessages = new ArrayList<Map<String, Object>>();
            
            if (system != null && !system.isEmpty()) {
                Map<String, Object> systemMsg = new HashMap<String, Object>();
                systemMsg.put("role", "system");
                systemMsg.put("content", system);
                openaiMessages.add(systemMsg);
            }
            
            // Convert messages to OpenAI format
            for (Message msg : messages) {
                Map<String, Object> msgMap = new HashMap<String, Object>();
                msgMap.put("role", msg.getRole());
                
                // Handle tool calls and results
                boolean hasToolCalls = msg.getToolCalls() != null && !msg.getToolCalls().isEmpty();
                boolean hasToolResults = msg.getToolResults() != null && !msg.getToolResults().isEmpty();
                
                if (hasToolCalls) {
                    List<Map<String, Object>> toolCalls = new ArrayList<Map<String, Object>>();
                    for (ToolUse tc : msg.getToolCalls()) {
                        Map<String, Object> tcMap = new HashMap<String, Object>();
                        tcMap.put("id", tc.getId());
                        tcMap.put("type", "function");
                        Map<String, Object> funcMap = new HashMap<String, Object>();
                        funcMap.put("name", tc.getName());
                        // Convert input map to JSON string
                        if (tc.getInput() != null) {
                            funcMap.put("arguments", mapper.writeValueAsString(tc.getInput()));
                        }
                        tcMap.put("function", funcMap);
                        toolCalls.add(tcMap);
                    }
                    msgMap.put("tool_calls", toolCalls);
                    msgMap.put("content", msg.getContent() != null ? msg.getContent() : "");
                }
                
                if (hasToolResults) {
                    List<Map<String, Object>> toolMessages = new ArrayList<Map<String, Object>>();
                    for (ToolResult tr : msg.getToolResults()) {
                        Map<String, Object> trMap = new HashMap<String, Object>();
                        trMap.put("role", "tool");
                        trMap.put("tool_call_id", tr.getToolUseId());
                        trMap.put("content", tr.getContent());
                        toolMessages.add(trMap);
                    }
                    // Add each tool result as separate message
                    openaiMessages.addAll(toolMessages);
                    // If message only has tool results (no tool calls), skip adding assistant message
                    if (!hasToolCalls) {
                        continue;
                    }
                }
                
                // Set content for messages without tool calls (tool calls branch already set content)
                if (!hasToolCalls && !hasToolResults) {
                    msgMap.put("content", msg.getContent() != null ? msg.getContent() : "");
                }
                
                openaiMessages.add(msgMap);
            }
            
            requestBody.put("messages", openaiMessages);
            
            // Add tools if provided
            if (tools != null && !tools.isEmpty()) {
                // Convert to OpenAI function format
                List<Map<String, Object>> functions = new ArrayList<Map<String, Object>>();
                for (Map<String, Object> tool : tools) {
                    Map<String, Object> func = new HashMap<String, Object>();
                    func.put("type", "function");
                    func.put("function", tool);
                    functions.add(func);
                }
                requestBody.put("tools", functions);
            }
            
            // Make request
            String url = config.getBaseUrl() + "/chat/completions";
            Request.Builder requestBuilder = new Request.Builder()
                    .url(url)
                    .addHeader("Authorization", "Bearer " + config.getApiKey())
                    .addHeader("Content-Type", "application/json")
                    .post(RequestBody.create(JSON, mapper.writeValueAsString(requestBody)));
            
            Request request = requestBuilder.build();
            
            try (Response response = client.newCall(request).execute()) {
                if (!response.isSuccessful()) {
                    String errorBody = response.body() != null ? response.body().string() : "";
                    throw new IOException("API request failed: " + response.code() + " - " + errorBody);
                }
                
                String responseBody = response.body().string();
                LLMResponse result = parseResponse(responseBody);
                
                long duration = System.currentTimeMillis() - startTime;
                tokenTracker.recordApiCall(model, result.getPromptTokens(), result.getCompletionTokens(), duration);
                
                return result;
            }
            
        } catch (Exception e) {
            throw new RuntimeException("LLM API call failed: " + e.getMessage(), e);
        }
    }
    
    /**
     * Parse OpenAI API response
     */
    private LLMResponse parseResponse(String responseBody) throws IOException {
        Map<String, Object> response = mapper.readValue(responseBody, 
                new TypeReference<Map<String, Object>>() {});
        
        LLMResponse result = new LLMResponse();
        result.setRawResponse(responseBody);
        
        // Parse usage
        Object usageObj = response.get("usage");
        if (usageObj instanceof Map) {
            @SuppressWarnings("unchecked")
            Map<String, Object> usage = (Map<String, Object>) usageObj;
            
            Object promptTokensObj = usage.get("prompt_tokens");
            if (promptTokensObj instanceof Number) {
                result.setPromptTokens(((Number) promptTokensObj).intValue());
            }
            
            Object completionTokensObj = usage.get("completion_tokens");
            if (completionTokensObj instanceof Number) {
                result.setCompletionTokens(((Number) completionTokensObj).intValue());
            }
            
            Object totalTokensObj = usage.get("total_tokens");
            if (totalTokensObj instanceof Number) {
                result.setTotalTokens(((Number) totalTokensObj).intValue());
            }
        }
        
        // Get choices
        Object choicesObj = response.get("choices");
        if (choicesObj instanceof List && !((List<?>) choicesObj).isEmpty()) {
            @SuppressWarnings("unchecked")
            Map<String, Object> choice = (Map<String, Object>) ((List<?>) choicesObj).get(0);
            
            // Get finish reason
            Object finishReason = choice.get("finish_reason");
            if (finishReason != null) {
                String reason = finishReason.toString();
                if ("tool_calls".equals(reason)) {
                    result.setStopReason("tool_use");
                } else if ("stop".equals(reason)) {
                    result.setStopReason("end_turn");
                } else {
                    result.setStopReason(reason);
                }
            }
            
            // Get message
            Object messageObj = choice.get("message");
            if (messageObj instanceof Map) {
                @SuppressWarnings("unchecked")
                Map<String, Object> message = (Map<String, Object>) messageObj;
                
                // Get content
                Object content = message.get("content");
                result.setContent(content != null ? content.toString() : "");
                
                // Get tool calls
                Object toolCallsObj = message.get("tool_calls");
                if (toolCallsObj instanceof List) {
                    @SuppressWarnings("unchecked")
                    List<Map<String, Object>> toolCallsList = (List<Map<String, Object>>) toolCallsObj;
                    List<ToolUse> toolCalls = new ArrayList<ToolUse>();
                    
                    for (Map<String, Object> tc : toolCallsList) {
                        ToolUse toolUse = new ToolUse();
                        toolUse.setId((String) tc.get("id"));
                        
                        Object funcObj = tc.get("function");
                        if (funcObj instanceof Map) {
                            @SuppressWarnings("unchecked")
                            Map<String, Object> func = (Map<String, Object>) funcObj;
                            toolUse.setName((String) func.get("name"));
                            
                            // Parse arguments JSON string
                            Object argsObj = func.get("arguments");
                            if (argsObj instanceof Map) {
                                @SuppressWarnings("unchecked")
                                Map<String, Object> args = (Map<String, Object>) argsObj;
                                toolUse.setInput(args);
                            } else if (argsObj instanceof String) {
                                // Parse JSON string to map
                                try {
                                    Map<String, Object> args = mapper.readValue(
                                            (String) argsObj, 
                                            new TypeReference<Map<String, Object>>() {});
                                    toolUse.setInput(args);
                                } catch (Exception ex) {
                                    Map<String, Object> args = new HashMap<String, Object>();
                                    args.put("input", String.valueOf(argsObj));
                                    toolUse.setInput(args);
                                }
                            }
                        }
                        
                        toolCalls.add(toolUse);
                    }
                    
                    result.setToolCalls(toolCalls);
                }
            }
        }
        
        return result;
    }
}
