package webber.vsb.agent.config;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

/**
 * Model Configuration Manager
 * 
 * Manages multiple model configurations saved to local files.
 */
public class ModelConfigManager {
    
    private static final String CONFIG_DIR = "model-configs";
    private static final String CONFIG_LIST_FILE = "model-configs.list";
    private static ModelConfigManager instance;
    private final File configDir;
    
    private ModelConfigManager() {
        this.configDir = new File(CONFIG_DIR);
        if (!configDir.exists()) {
            configDir.mkdirs();
        }
        File legacyDir = new File(new File(Config.getInstance().getWorkDir(), "code"), CONFIG_DIR);
        if (legacyDir.exists() && legacyDir.isDirectory()) {
            File[] legacyFiles = legacyDir.listFiles();
            if (legacyFiles != null) {
                for (int i = 0; i < legacyFiles.length; i++) {
                    File file = legacyFiles[i];
                    if (file == null || !file.isFile()) {
                        continue;
                    }
                    File target = new File(configDir, file.getName());
                    if (!target.exists()) {
                        file.renameTo(target);
                    }
                }
            }
        }
    }
    
    public static synchronized ModelConfigManager getInstance() {
        if (instance == null) {
            instance = new ModelConfigManager();
        }
        return instance;
    }
    
    /**
     * Save a model configuration
     */
    public boolean saveConfig(String name, String model, String apiKey, String baseUrl, 
                             String proxyHost, int proxyPort) {
        try {
            File configFile = new File(configDir, name + ".properties");
            Properties props = new Properties();
            
            props.setProperty("name", name);
            props.setProperty("model", model);
            props.setProperty("api_key", apiKey);
            props.setProperty("base_url", baseUrl != null ? baseUrl : "");
            props.setProperty("proxy_host", proxyHost != null ? proxyHost : "");
            props.setProperty("proxy_port", String.valueOf(proxyPort));
            
            FileOutputStream fos = null;
            OutputStreamWriter writer = null;
            try {
                fos = new FileOutputStream(configFile);
                writer = new OutputStreamWriter(fos, StandardCharsets.UTF_8);
                props.store(writer, "Model Configuration: " + name);
            } finally {
                if (writer != null) {
                    try { writer.close(); } catch (IOException e) { }
                } else if (fos != null) {
                    try { fos.close(); } catch (IOException e) { }
                }
            }
            
            // Add to list
            addToList(name);
            
            return true;
        } catch (IOException e) {
            System.err.println("Failed to save config: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Load a model configuration
     */
    public Properties loadConfig(String name) {
        try {
            File configFile = new File(configDir, name + ".properties");
            if (!configFile.exists()) {
                return null;
            }
            
            Properties props = new Properties();
            FileInputStream fis = null;
            InputStreamReader reader = null;
            try {
                fis = new FileInputStream(configFile);
                reader = new InputStreamReader(fis, StandardCharsets.UTF_8);
                props.load(reader);
            } finally {
                if (reader != null) {
                    try { reader.close(); } catch (IOException e) { }
                } else if (fis != null) {
                    try { fis.close(); } catch (IOException e) { }
                }
            }
            
            return props;
        } catch (IOException e) {
            System.err.println("Failed to load config: " + e.getMessage());
            return null;
        }
    }
    
    /**
     * Delete a model configuration
     */
    public boolean deleteConfig(String name) {
        try {
            File configFile = new File(configDir, name + ".properties");
            if (configFile.exists()) {
                configFile.delete();
                removeFromList(name);
                return true;
            }
            return false;
        } catch (Exception e) {
            System.err.println("Failed to delete config: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Get list of all saved configurations
     */
    public List<String> getConfigList() {
        List<String> configs = new ArrayList<String>();
        
        File[] files = configDir.listFiles();
        
        if (files != null) {
            for (File file : files) {
                if (file.getName().endsWith(".properties") && !file.getName().equals(CONFIG_LIST_FILE)) {
                    String name = file.getName().replace(".properties", "");
                    configs.add(name);
                }
            }
        }
        
        return configs;
    }
    
    /**
     * Apply a configuration (set as current)
     */
    public boolean applyConfig(String name) {
        Properties props = loadConfig(name);
        if (props == null) {
            return false;
        }
        
        Config config = Config.getInstance();
        
        // Update config (these will only take effect for new Agent instances)
        String model = props.getProperty("model");
        String apiKey = props.getProperty("api_key");
        
        if (model != null && !model.isEmpty()) {
            System.setProperty("model", model);
        }
        if (apiKey != null && !apiKey.isEmpty()) {
            System.setProperty("api_key", apiKey);
        }
        
        String baseUrl = props.getProperty("base_url");
        if (baseUrl != null && !baseUrl.isEmpty()) {
            System.setProperty("base_url", baseUrl);
        }
        
        String proxyHost = props.getProperty("proxy_host");
        if (proxyHost != null && !proxyHost.isEmpty()) {
            System.setProperty("proxy_host", proxyHost);
        }
        
        String proxyPort = props.getProperty("proxy_port");
        if (proxyPort != null && !proxyPort.isEmpty()) {
            System.setProperty("proxy_port", proxyPort);
        }
        
        // Reset config singleton to reload
        Config.reset();
        
        return true;
    }
    
    private void addToList(String name) {
        List<String> list = getConfigList();
        if (!list.contains(name)) {
            list.add(name);
        }
    }
    
    private void removeFromList(String name) {
        // Handled by getConfigList() scanning directory
    }
}
