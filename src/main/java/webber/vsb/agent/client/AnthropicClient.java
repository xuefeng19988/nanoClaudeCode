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
 * Anthropic API client implementation.
 * Supports Claude models via Anthropic's Messages API.
 */
public class AnthropicClient implements LLMClient {
    
    private static final MediaType JSON = MediaType.parse("application/json; charset=utf-8");
    private final OkHttpClient client;
    private final ObjectMapper mapper;
    private final Config config;
    private final Logger logger;
    private final TokenTracker tokenTracker;
    
    public AnthropicClient() {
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
            
            // Add system message
            if (system != null && !system.isEmpty()) {
                requestBody.put("system", system);
            }
            
            // Convert messages to Anthropic format
            List<Object> anthropicMessages = new ArrayList<Object>();
            for (Message msg : messages) {
                Object msgFormat = msg.toAnthropicFormat();
                if (msgFormat instanceof List) {
                    @SuppressWarnings("unchecked")
                    List<Object> blocks = (List<Object>) msgFormat;
                    for (Object block : blocks) {
                        if (block instanceof Map) {
                            @SuppressWarnings("unchecked")
                            Map<String, Object> m = (Map<String, Object>) block;
                            if (m.get("type") != null) {
                                anthropicMessages.add(m);
                            }
                        }
                    }
                } else if (msgFormat instanceof String && msgFormat != null) {
                    Map<String, Object> m = new HashMap<String, Object>();
                    m.put("role", msg.getRole());
                    m.put("content", msgFormat);
                    anthropicMessages.add(m);
                }
            }
            requestBody.put("messages", anthropicMessages);
            
            // Add tools if provided
            if (tools != null && !tools.isEmpty()) {
                requestBody.put("tools", tools);
            }
            
            // Make request
            String url = config.getBaseUrl() + "/v1/messages";
            Request.Builder requestBuilder = new Request.Builder()
                    .url(url)
                    .addHeader("x-api-key", config.getApiKey())
                    .addHeader("anthropic-version", "2023-06-01")
                    .post(RequestBody.create(JSON, mapper.writeValueAsString(requestBody)));
            
            Request request = requestBuilder.build();
            
            try (Response response = client.newCall(request).execute()) {
                long duration = System.currentTimeMillis() - startTime;
                
                if (!response.isSuccessful()) {
                    String errorBody = response.body() != null ? response.body().string() : "";
                    logger.error("API request failed: " + response.code() + " - " + errorBody);
                    throw new IOException("API request failed: " + response.code() + " - " + errorBody);
                }
                
                String responseBody = response.body().string();
                LLMResponse result = parseResponse(responseBody);
                
                // Track token usage
                if (result.getTotalTokens() > 0) {
                    tokenTracker.recordApiCall(model, result.getPromptTokens(), 
                            result.getCompletionTokens(), duration);
                }
                
                return result;
            }
            
        } catch (Exception e) {
            logger.error("LLM API call failed", e);
            throw new RuntimeException("LLM API call failed: " + e.getMessage(), e);
        }
    }
    
    /**
     * Parse Anthropic API response
     */
    private LLMResponse parseResponse(String responseBody) throws IOException {
        Map<String, Object> response = mapper.readValue(responseBody, 
                new TypeReference<Map<String, Object>>() {});
        
        LLMResponse result = new LLMResponse();
        result.setRawResponse(responseBody);
        
        // Get stop reason
        Object stopReasonObj = response.get("stop_reason");
        if (stopReasonObj != null) {
            result.setStopReason(stopReasonObj.toString());
        }
        
        // Get content
        Object contentObj = response.get("content");
        if (contentObj instanceof List) {
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> contents = (List<Map<String, Object>>) contentObj;
            StringBuilder textContent = new StringBuilder();
            List<ToolUse> toolCalls = new ArrayList<ToolUse>();
            
            for (Map<String, Object> content : contents) {
                String type = (String) content.get("type");
                if ("text".equals(type)) {
                    textContent.append(content.get("text"));
                } else if ("tool_use".equals(type)) {
                    toolCalls.add(ToolUse.fromAnthropicBlock(content));
                }
            }
            
            result.setContent(textContent.toString());
            result.setToolCalls(toolCalls.isEmpty() ? null : toolCalls);
        }
        
        // Get token usage
        Object usageObj = response.get("usage");
        if (usageObj instanceof Map) {
            @SuppressWarnings("unchecked")
            Map<String, Object> usage = (Map<String, Object>) usageObj;
            Object inputTokens = usage.get("input_tokens");
            Object outputTokens = usage.get("output_tokens");
            
            if (inputTokens instanceof Number) {
                result.setPromptTokens(((Number) inputTokens).intValue());
            }
            if (outputTokens instanceof Number) {
                result.setCompletionTokens(((Number) outputTokens).intValue());
            }
            result.setTotalTokens(result.getPromptTokens() + result.getCompletionTokens());
        }
        
        return result;
    }
    
    /**
     * Convert messages to Anthropic tool_result format for function responses
     */
    public static List<Map<String, Object>> convertToolResults(List<Message> messages) {
        List<Map<String, Object>> results = new ArrayList<Map<String, Object>>();
        
        for (Message msg : messages) {
            if (msg.getToolResults() != null) {
                for (ToolResult tr : msg.getToolResults()) {
                    results.add(tr.toAnthropicBlock());
                }
            }
        }
        
        return results;
    }
}
