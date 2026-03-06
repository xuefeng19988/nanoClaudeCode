package webber.vsb.agent;

import webber.vsb.agent.config.Config;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Unit tests for Config class.
 */
public class ConfigTest {
    
    @Before
    public void setUp() {
        // Reset singleton before each test
        Config.reset();
    }
    
    @After
    public void tearDown() {
        Config.reset();
    }
    
    @Test
    public void testDefaultValues() {
        // Set required system properties
        System.setProperty("model", "test-model");
        System.setProperty("api_key", "test-key");
        
        Config config = Config.getInstance();
        
        assertEquals("test-model", config.getModel());
        assertEquals("test-key", config.getApiKey());
        assertEquals("https://api.anthropic.com", config.getBaseUrl());
        assertEquals("127.0.0.1", config.getProxyHost());
        assertEquals(10809, config.getProxyPort());
    }
    
    @Test
    public void testCustomBaseUrl() {
        System.setProperty("model", "test-model");
        System.setProperty("api_key", "test-key");
        System.setProperty("base_url", "https://api.openai.com/v1");
        
        Config config = Config.getInstance();
        
        assertEquals("https://api.openai.com/v1", config.getBaseUrl());
        assertFalse(config.isAnthropic());
    }
    
    @Test
    public void testAnthropicDetection() {
        System.setProperty("model", "test-model");
        System.setProperty("api_key", "test-key");
        System.setProperty("base_url", "https://api.anthropic.com");
        
        Config config = Config.getInstance();
        
        assertTrue(config.isAnthropic());
    }
    
    @Test
    public void testProxyDetection() {
        System.setProperty("model", "test-model");
        System.setProperty("api_key", "test-key");
        System.setProperty("proxy_host", "");
        System.setProperty("proxy_port", "0");
        
        Config config = Config.getInstance();
        
        assertFalse(config.hasProxy());
    }
    
    @Test
    public void testProxyEnabled() {
        System.setProperty("model", "test-model");
        System.setProperty("api_key", "test-key");
        System.setProperty("proxy_host", "192.168.1.1");
        System.setProperty("proxy_port", "3128");
        
        Config config = Config.getInstance();
        
        assertTrue(config.hasProxy());
        assertEquals("192.168.1.1", config.getProxyHost());
        assertEquals(3128, config.getProxyPort());
    }
    
    @Test
    public void testMaxTokens() {
        System.setProperty("model", "test-model");
        System.setProperty("api_key", "test-key");
        System.setProperty("max_tokens", "8192");
        
        Config config = Config.getInstance();
        
        assertEquals(8192, config.getMaxTokens());
    }
    
    @Test
    public void testTimeout() {
        System.setProperty("model", "test-model");
        System.setProperty("api_key", "test-key");
        System.setProperty("timeout", "60");
        
        Config config = Config.getInstance();
        
        assertEquals(60, config.getTimeout());
    }
    
    @Test(expected = IllegalStateException.class)
    public void testMissingModel() {
        // Don't set model
        System.setProperty("api_key", "test-key");
        
        Config config = Config.getInstance();
        config.validate();
    }
    
    @Test(expected = IllegalStateException.class)
    public void testMissingApiKey() {
        System.setProperty("model", "test-model");
        // Don't set api_key
        
        Config config = Config.getInstance();
        config.validate();
    }
    
    @Test
    public void testValidationSuccess() {
        System.setProperty("model", "test-model");
        System.setProperty("api_key", "test-key");
        
        Config config = Config.getInstance();
        
        // Should not throw
        config.validate();
    }
    
    @Test
    public void testInvalidIntParsing() {
        System.setProperty("model", "test-model");
        System.setProperty("api_key", "test-key");
        System.setProperty("max_tokens", "invalid");
        
        Config config = Config.getInstance();
        
        // Should use default value
        assertEquals(4096, config.getMaxTokens());
    }
}
