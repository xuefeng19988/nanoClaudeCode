package webber.vsb.agent.config;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

/**
 * Configuration class that reads settings from system properties.
 * 
 * Supported system properties (-D):
 *   - model: Model ID (required)
 *   - api_key: API Key (required)
 *   - base_url: API base URL (default: https://api.anthropic.com)
 *   - proxy_host: Proxy host (default: 127.0.0.1)
 *   - proxy_port: Proxy port (default: 10809)
 *   - system_prompt: System prompt (default: Coding Agent prompt)
 *   - max_tokens: Max tokens per response (default: 4096)
 *   - timeout: Request timeout in seconds (default: 120)
 *   - workdir: Working directory (default: current directory)
 * 
 * Example:
 *   java -Dmodel=claude-sonnet-4-20250514 -Dapi_key=sk-xxx -jar agent.jar
 */
public class Config {
    
    private static final String DEFAULT_ANTHROPIC_BASE_URL = "https://api.anthropic.com";
    private static final String DEFAULT_OPENAI_BASE_URL = "https://api.openai.com/v1";
    private static final String DEFAULT_DEEPSEEK_BASE_URL = "https://api.deepseek.com/v1";
    private static final int DEFAULT_MAX_TOKENS = 4096;
    private static final int DEFAULT_TIMEOUT = 600; // 10 minutes
    private static final String DEFAULT_PROXY_HOST = "127.0.0.1";
    private static final int DEFAULT_PROXY_PORT = 10809;
    private static final String DEFAULT_ALLOWED_IPS = "127.0.0.1,localhost,::1";
    
    private String model;
    private String apiKey;
    private String baseUrl;
    private String proxyHost;
    private int proxyPort;
    private String systemPrompt;
    private int maxTokens;
    private int timeout;
    private String workDir;
    private String uiThinkingMessage;
    private String uiWelcomeMessage;
    private String allowedIps;
    
    private static Config instance;
    
    private Config() {
        loadFromSystemProperties();
        loadFromConfigFile();
    }
    
    public static synchronized Config getInstance() {
        if (instance == null) {
            instance = new Config();
        }
        return instance;
    }
    
    /**
     * Load configuration from system properties (-D parameters)
     */
    private void loadFromSystemProperties() {
        this.model = getSystemProperty("model", null);
        this.apiKey = getSystemProperty("api_key", null);
        this.baseUrl = normalizeBaseUrl(getSystemProperty("base_url", DEFAULT_ANTHROPIC_BASE_URL));
        this.proxyHost = getSystemProperty("proxy_host", DEFAULT_PROXY_HOST);
        this.proxyPort = parseInt(getSystemProperty("proxy_port", String.valueOf(DEFAULT_PROXY_PORT)), DEFAULT_PROXY_PORT);
        this.systemPrompt = getSystemProperty("system_prompt", null);
        this.maxTokens = parseInt(getSystemProperty("max_tokens", String.valueOf(DEFAULT_MAX_TOKENS)), DEFAULT_MAX_TOKENS);
        this.timeout = parseInt(getSystemProperty("timeout", String.valueOf(DEFAULT_TIMEOUT)), DEFAULT_TIMEOUT);
        this.workDir = getSystemProperty("workdir", System.getProperty("user.dir"));
        this.uiThinkingMessage = getSystemProperty("ui_thinking_message", null);
        this.uiWelcomeMessage = getSystemProperty("ui_welcome_message", null);
        this.allowedIps = getSystemProperty("allowed_ips", DEFAULT_ALLOWED_IPS);
        
        // Set default system prompt if not provided
        if (this.systemPrompt == null || this.systemPrompt.isEmpty()) {
            this.systemPrompt = "You are a coding agent at " + this.workDir + ". Use tools to solve tasks. Act, don't explain.";
        }
    }
    
    /**
     * Load additional configuration from config.properties file if exists
     */
    private void loadFromConfigFile() {
        File configFile = resolveConfigFile(true);
        if (configFile.exists()) {
            Properties props = new Properties();
            FileInputStream fis = null;
            try {
                fis = new FileInputStream(configFile);
                props.load(fis);
                
                // Always use config file values if present - config file takes precedence over system properties
                String configModel = props.getProperty("model");
                String configApiKey = props.getProperty("api_key");
                String configBaseUrl = props.getProperty("base_url");
                String configProxyHost = props.getProperty("proxy_host");
                String configProxyPort = props.getProperty("proxy_port");
                String configSystemPrompt = props.getProperty("system_prompt");
                String configMaxTokens = props.getProperty("max_tokens");
                String configTimeout = props.getProperty("timeout");
                String configWorkDir = props.getProperty("workdir");
                String configUiThinkingMessage = props.getProperty("ui_thinking_message");
                String configUiWelcomeMessage = props.getProperty("ui_welcome_message");
                String configAllowedIps = props.getProperty("allowed_ips");
                
                // Override with config file values
                if (configModel != null && !configModel.isEmpty()) model = configModel;
                if (configApiKey != null && !configApiKey.isEmpty()) apiKey = configApiKey;
                if (configBaseUrl != null && !configBaseUrl.isEmpty()) baseUrl = configBaseUrl;
                if (configProxyHost != null && !configProxyHost.isEmpty()) proxyHost = configProxyHost;
                if (configProxyPort != null && !configProxyPort.isEmpty()) proxyPort = parseInt(configProxyPort, DEFAULT_PROXY_PORT);
                if (configSystemPrompt != null && !configSystemPrompt.isEmpty()) systemPrompt = configSystemPrompt;
                if (configMaxTokens != null && !configMaxTokens.isEmpty()) maxTokens = parseInt(configMaxTokens, DEFAULT_MAX_TOKENS);
                if (configTimeout != null && !configTimeout.isEmpty()) timeout = parseInt(configTimeout, DEFAULT_TIMEOUT);
                if (configWorkDir != null && !configWorkDir.isEmpty()) workDir = configWorkDir;
                if (configUiThinkingMessage != null && !configUiThinkingMessage.isEmpty()) uiThinkingMessage = configUiThinkingMessage;
                if (configUiWelcomeMessage != null && !configUiWelcomeMessage.isEmpty()) uiWelcomeMessage = configUiWelcomeMessage;
                if (configAllowedIps != null && !configAllowedIps.isEmpty()) allowedIps = configAllowedIps;
                
                // Normalize base URL
                if (baseUrl != null) {
                    baseUrl = normalizeBaseUrl(baseUrl);
                }
            } catch (IOException e) {
                System.err.println("Warning: Failed to load config.properties: " + e.getMessage());
            } finally {
                if (fis != null) {
                    try { fis.close(); } catch (IOException e) { /* ignore */ }
                }
            }
        }
    }
    
    /**
     * Normalize base URL by removing trailing slash and chat/completions suffix
     */
    private String normalizeBaseUrl(String url) {
        if (url == null) return null;
        String normalized = url.trim();
        if (normalized.endsWith("/")) {
            normalized = normalized.substring(0, normalized.length() - 1);
        }
        if (normalized.endsWith("/chat/completions")) {
            normalized = normalized.substring(0, normalized.length() - "/chat/completions".length());
        }
        if (normalized.endsWith("/")) {
            normalized = normalized.substring(0, normalized.length() - 1);
        }
        return normalized;
    }

    private String getSystemProperty(String key, String defaultValue) {
        String value = System.getProperty(key);
        if (value == null || value.isEmpty()) {
            // Also check environment variable
            value = System.getenv(key.toUpperCase().replace("-", "_"));
            if (value == null || value.isEmpty()) {
                return defaultValue;
            }
        }
        return value;
    }
    
    private int parseInt(String value, int defaultValue) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }
    
    /**
     * Validate required configuration
     */
    public void validate() throws IllegalStateException {
        if (model == null || model.isEmpty()) {
            throw new IllegalStateException("Required parameter 'model' is not set. Use -Dmodel=...");
        }
        if (apiKey == null || apiKey.isEmpty()) {
            throw new IllegalStateException("Required parameter 'api_key' is not set. Use -Dapi_key=...");
        }
    }
    
    // Getters
    public String getModel() { return model; }
    public String getApiKey() { return apiKey; }
    public String getBaseUrl() { return baseUrl; }
    public String getProxyHost() { return proxyHost; }
    public int getProxyPort() { return proxyPort; }
    public String getSystemPrompt() { return systemPrompt; }
    public int getMaxTokens() { return maxTokens; }
    public int getTimeout() { return timeout; }
    public String getWorkDir() { return workDir; }
    public String getUiThinkingMessage() { return uiThinkingMessage; }
    public String getUiWelcomeMessage() { return uiWelcomeMessage; }
    public String getAllowedIps() { return allowedIps; }
    
    // Setters for runtime configuration
    public void setModel(String model) { this.model = model; }
    public void setApiKey(String apiKey) { this.apiKey = apiKey; }
    public void setBaseUrl(String baseUrl) { this.baseUrl = baseUrl; }
    public void setProxyHost(String proxyHost) { this.proxyHost = proxyHost; }
    public void setProxyPort(int proxyPort) { this.proxyPort = proxyPort; }
    public void setAllowedIps(String allowedIps) { this.allowedIps = allowedIps; }
    
    /**
     * Check if proxy is configured
     */
    public boolean hasProxy() {
        return proxyHost != null && !proxyHost.isEmpty() && proxyPort > 0;
    }
    
    /**
     * Check if using Anthropic API
     */
    public boolean isAnthropic() {
        return baseUrl != null && baseUrl.contains("anthropic");
    }
    
    /**
     * Check if using DeepSeek API
     */
    public boolean isDeepSeek() {
        return baseUrl != null && baseUrl.contains("deepseek");
    }
    
    /**
     * Print current configuration
     */
    public void printConfig() {
        System.out.println("=== Agent Configuration ===");
        System.out.println("Model: " + model);
        System.out.println("API URL: " + baseUrl);
        if (hasProxy()) {
            System.out.println("Proxy: " + proxyHost + ":" + proxyPort);
        } else {
            System.out.println("Proxy: (none)");
        }
        System.out.println("Max Tokens: " + maxTokens);
        System.out.println("Timeout: " + timeout + "s");
        System.out.println("Working Dir: " + workDir);
        if (uiThinkingMessage != null && !uiThinkingMessage.isEmpty()) {
            System.out.println("UI Thinking Message: " + uiThinkingMessage);
        }
        if (uiWelcomeMessage != null && !uiWelcomeMessage.isEmpty()) {
            System.out.println("UI Welcome Message: " + uiWelcomeMessage);
        }
        if (allowedIps != null && !allowedIps.isEmpty()) {
            System.out.println("Allowed IPs: " + allowedIps);
        }
        System.out.println("==========================");
    }
    
    /**
     * Save current configuration to config.properties file
     */
    public synchronized void saveToConfigFile() {
        Properties props = new Properties();
        
        // Set all current config values
        if (model != null) props.setProperty("model", model);
        if (apiKey != null) props.setProperty("api_key", apiKey);
        if (baseUrl != null) props.setProperty("base_url", baseUrl);
        if (proxyHost != null) props.setProperty("proxy_host", proxyHost);
        props.setProperty("proxy_port", String.valueOf(proxyPort));
        if (systemPrompt != null) props.setProperty("system_prompt", systemPrompt);
        props.setProperty("max_tokens", String.valueOf(maxTokens));
        props.setProperty("timeout", String.valueOf(timeout));
        if (workDir != null) props.setProperty("workdir", workDir);
        if (uiThinkingMessage != null) props.setProperty("ui_thinking_message", uiThinkingMessage);
        if (uiWelcomeMessage != null) props.setProperty("ui_welcome_message", uiWelcomeMessage);
        if (allowedIps != null) props.setProperty("allowed_ips", allowedIps);
        
        File configFile = resolveConfigFile(false);
        FileOutputStream fos = null;
        OutputStreamWriter writer = null;
        try {
            fos = new FileOutputStream(configFile);
            writer = new OutputStreamWriter(fos, StandardCharsets.UTF_8);
            props.store(writer, "Java Claude Agent Configuration - Auto-generated");
            System.out.println("Configuration saved to " + configFile.getAbsolutePath());
        } catch (IOException e) {
            System.err.println("Error saving config.properties: " + e.getMessage());
        } finally {
            if (writer != null) {
                try { writer.close(); } catch (IOException e) { /* ignore */ }
            } else if (fos != null) {
                try { fos.close(); } catch (IOException e) { /* ignore */ }
            }
        }
    }
    
    /**
     * Save current configuration to a specific file
     */
    public synchronized void saveToConfigFile(String filePath) {
        Properties props = new Properties();
        
        // Set all current config values
        if (model != null) props.setProperty("model", model);
        if (apiKey != null) props.setProperty("api_key", apiKey);
        if (baseUrl != null) props.setProperty("base_url", baseUrl);
        if (proxyHost != null) props.setProperty("proxy_host", proxyHost);
        props.setProperty("proxy_port", String.valueOf(proxyPort));
        if (systemPrompt != null) props.setProperty("system_prompt", systemPrompt);
        props.setProperty("max_tokens", String.valueOf(maxTokens));
        props.setProperty("timeout", String.valueOf(timeout));
        if (workDir != null) props.setProperty("workdir", workDir);
        if (uiThinkingMessage != null) props.setProperty("ui_thinking_message", uiThinkingMessage);
        if (uiWelcomeMessage != null) props.setProperty("ui_welcome_message", uiWelcomeMessage);
        if (allowedIps != null) props.setProperty("allowed_ips", allowedIps);
        
        File configFile = new File(filePath);
        FileOutputStream fos = null;
        OutputStreamWriter writer = null;
        try {
            fos = new FileOutputStream(configFile);
            writer = new OutputStreamWriter(fos, StandardCharsets.UTF_8);
            props.store(writer, "Java Claude Agent Configuration - Auto-generated");
        } catch (IOException e) {
            System.err.println("Error saving config to " + filePath + ": " + e.getMessage());
        } finally {
            if (writer != null) {
                try { writer.close(); } catch (IOException e) { /* ignore */ }
            } else if (fos != null) {
                try { fos.close(); } catch (IOException e) { /* ignore */ }
            }
        }
    }

    private File resolveConfigFile(boolean forRead) {
        File confDir = new File(workDir, "conf");
        File target = new File(confDir, "config.properties");

        File legacyRoot = new File(workDir, "config.properties");
        File legacyCode = new File(new File(workDir, "code"), "config.properties");

        if (!target.exists()) {
            if (legacyRoot.exists()) {
                moveFile(legacyRoot, target);
            } else if (legacyCode.exists()) {
                moveFile(legacyCode, target);
            }
        }

        if (!confDir.exists()) {
            confDir.mkdirs();
        }

        return target;
    }

    private void moveFile(File from, File to) {
        if (from == null || to == null) {
            return;
        }
        try {
            if (to.getParentFile() != null && !to.getParentFile().exists()) {
                to.getParentFile().mkdirs();
            }
            Files.move(from.toPath(), to.toPath(), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            try {
                Files.copy(from.toPath(), to.toPath(), StandardCopyOption.REPLACE_EXISTING);
                Files.delete(from.toPath());
            } catch (IOException ignored) {
            }
        }
    }

    /**
     * Reset singleton instance (for testing)
     */
    public static synchronized void reset() {
        instance = null;
    }
}
