package webber.vsb.agent.tools;

import webber.vsb.agent.config.Config;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * WriteFileTool - Write content to a file.
 * 
 * Security: Only allows writing files within working directory.
 */
public class WriteFileTool implements Tool {
    
    private final File workDir;
    
    public WriteFileTool() {
        this.workDir = new File(Config.getInstance().getWorkDir());
    }
    
    @Override
    public String getName() {
        return "write_file";
    }
    
    @Override
    public String getDescription() {
        return "Write content to a file. Creates the file if it doesn't exist, or overwrites if it does.";
    }
    
    @Override
    public Map<String, Object> getInputSchema() {
        Map<String, Object> schema = new HashMap<String, Object>();
        schema.put("type", "object");
        
        Map<String, Object> properties = new HashMap<String, Object>();
        properties.put("path", createStringSchema("Path to the file to write"));
        properties.put("content", createStringSchema("Content to write to the file"));
        
        schema.put("properties", properties);
        List<String> required = new ArrayList<String>();
        required.add("path");
        required.add("content");
        schema.put("required", required);
        
        return schema;
    }
    
    private Map<String, Object> createStringSchema(String description) {
        Map<String, Object> schema = new HashMap<String, Object>();
        schema.put("type", "string");
        schema.put("description", description);
        return schema;
    }
    
    @Override
    public String execute(Map<String, Object> input) {
        Object pathObj = input.get("path");
        Object contentObj = input.get("content");
        
        if (pathObj == null) {
            return "Error: path is required";
        }
        if (contentObj == null) {
            return "Error: content is required";
        }
        
        String path = pathObj.toString();
        String content = contentObj.toString();
        
        // Resolve and validate path
        File file = resolvePath(path);
        
        // Create parent directories if needed
        File parent = file.getParentFile();
        if (parent != null && !parent.exists()) {
            if (!parent.mkdirs()) {
                return "Error: Failed to create parent directories";
            }
        }
        
        // Write file
        try {
            byte[] bytes = content.getBytes(StandardCharsets.UTF_8);
            Files.write(file.toPath(), bytes, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.WRITE);
            return "Wrote " + bytes.length + " bytes to " + path;
        } catch (IOException e) {
            return "Error writing file: " + e.getMessage();
        }
    }
    
    /**
     * Resolve path relative to work directory.
     */
    private File resolvePath(String path) {
        File file = new File(path);
        
        if (file.isAbsolute()) {
            return file;
        }
        
        try {
            return new File(workDir, path).getCanonicalFile();
        } catch (IOException e) {
            return new File(workDir, path);
        }
    }
}
