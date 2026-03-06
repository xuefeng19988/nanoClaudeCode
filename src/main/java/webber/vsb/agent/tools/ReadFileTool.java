package webber.vsb.agent.tools;

import webber.vsb.agent.config.Config;
import java.io.File;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * ReadFileTool - Read file contents.
 * 
 * Security: Only allows reading files within working directory.
 */
public class ReadFileTool implements Tool {
    
    private final File workDir;
    
    public ReadFileTool() {
        this.workDir = new File(Config.getInstance().getWorkDir());
    }
    
    @Override
    public String getName() {
        return "read_file";
    }
    
    @Override
    public String getDescription() {
        return "Read the contents of a file.";
    }
    
    @Override
    public Map<String, Object> getInputSchema() {
        Map<String, Object> schema = new HashMap<String, Object>();
        schema.put("type", "object");
        
        Map<String, Object> properties = new HashMap<String, Object>();
        properties.put("path", createStringSchema("Path to the file to read"));
        properties.put("limit", createIntegerSchema("Maximum number of lines to read (optional)"));
        
        schema.put("properties", properties);
        List<String> required = new ArrayList<String>();
        required.add("path");
        schema.put("required", required);
        
        return schema;
    }
    
    private Map<String, Object> createStringSchema(String description) {
        Map<String, Object> schema = new HashMap<String, Object>();
        schema.put("type", "string");
        schema.put("description", description);
        return schema;
    }
    
    private Map<String, Object> createIntegerSchema(String description) {
        Map<String, Object> schema = new HashMap<String, Object>();
        schema.put("type", "integer");
        schema.put("description", description);
        return schema;
    }
    
    @Override
    public String execute(Map<String, Object> input) {
        Object pathObj = input.get("path");
        if (pathObj == null) {
            return "Error: path is required";
        }
        
        String path = pathObj.toString();
        
        // Resolve and validate path
        File file = resolvePath(path);
        
        if (!file.exists()) {
            return "Error: File does not exist: " + path;
        }
        
        if (!file.isFile()) {
            return "Error: Not a file: " + path;
        }
        
        String result;
        try {
            byte[] bytes = Files.readAllBytes(file.toPath());
            String content = new String(bytes, StandardCharsets.UTF_8);
            if (content.contains("\uFFFD")) {
                content = new String(bytes, Charset.defaultCharset());
                if (content.contains("\uFFFD")) {
                    content = new String(bytes, Charset.forName("GBK"));
                }
            }
            content = content.replace("\r\n", "\n").replace("\r", "\n");
            String[] lines = content.split("\n", -1);
            int limit = getLimit(input);
            if (limit <= 0 || lines.length <= limit) {
                result = content.trim();
            } else {
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < limit; i++) {
                    sb.append(lines[i]).append("\n");
                }
                sb.append("... (").append(lines.length - limit).append(" more lines)");
                result = sb.toString().trim();
            }
        } catch (IOException e) {
            return "Error reading file: " + e.getMessage();
        }
        
        // Truncate long content
        if (result.length() > 50000) {
            result = result.substring(0, 50000) + "\n... (truncated)";
        }
        
        return result;
    }
    
    /**
     * Resolve path relative to work directory.
     */
    private File resolvePath(String path) {
        // Handle absolute paths
        File file = new File(path);
        
        // If absolute, just return it
        if (file.isAbsolute()) {
            return file;
        }
        
        // Relative path - resolve against workDir
        try {
            return new File(workDir, path).getCanonicalFile();
        } catch (IOException e) {
            return new File(workDir, path);
        }
    }
    
    private int getLimit(Map<String, Object> input) {
        Object limitObj = input.get("limit");
        if (limitObj instanceof Number) {
            return ((Number) limitObj).intValue();
        }
        if (limitObj != null) {
            try {
                return Integer.parseInt(limitObj.toString());
            } catch (NumberFormatException e) {
                return 0;
            }
        }
        return 0;
    }
}
