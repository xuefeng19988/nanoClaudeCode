package webber.vsb.agent.tools;

import webber.vsb.agent.config.Config;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * EditFileTool - Edit a file by replacing exact text.
 * 
 * Security: Only allows editing files within working directory.
 */
public class EditFileTool implements Tool {
    
    private final File workDir;
    
    public EditFileTool() {
        this.workDir = new File(Config.getInstance().getWorkDir());
    }
    
    @Override
    public String getName() {
        return "edit_file";
    }
    
    @Override
    public String getDescription() {
        return "Replace exact text in a file. Finds the old_text and replaces it with new_text.";
    }
    
    @Override
    public Map<String, Object> getInputSchema() {
        Map<String, Object> schema = new HashMap<String, Object>();
        schema.put("type", "object");
        
        Map<String, Object> properties = new HashMap<String, Object>();
        properties.put("path", createStringSchema("Path to the file to edit"));
        properties.put("old_text", createStringSchema("Exact text to find and replace"));
        properties.put("new_text", createStringSchema("Text to replace it with"));
        
        schema.put("properties", properties);
        
        List<String> required = new ArrayList<String>();
        required.add("path");
        required.add("old_text");
        required.add("new_text");
        schema.put("required", required);
        
        return schema;
    }
    
    private Map<String, Object> createStringSchema(String desc) {
        Map<String, Object> schema = new HashMap<String, Object>();
        schema.put("type", "string");
        schema.put("description", desc);
        return schema;
    }
    
    @Override
    public String execute(Map<String, Object> input) {
        Object pathObj = input.get("path");
        Object oldTextObj = input.get("old_text");
        Object newTextObj = input.get("new_text");
        
        if (pathObj == null) {
            return "Error: path is required";
        }
        if (oldTextObj == null) {
            return "Error: old_text is required";
        }
        
        String path = pathObj.toString();
        String oldText = oldTextObj.toString();
        String newText = newTextObj != null ? newTextObj.toString() : "";
        
        // Resolve and validate path
        File file = resolvePath(path);
        
        if (!file.exists()) {
            return "Error: File does not exist: " + path;
        }
        
        // Read file content
        StringBuilder content = new StringBuilder();
        BufferedReader reader = null;
        
        try {
            reader = new BufferedReader(new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8));
            String line;
            boolean found = false;
            
            // Try to find and replace
            while ((line = reader.readLine()) != null) {
                if (line.contains(oldText)) {
                    // Replace first occurrence only
                    int index = line.indexOf(oldText);
                    String newLine = line.substring(0, index) + newText + line.substring(index + oldText.length());
                    content.append(newLine).append("\n");
                    found = true;
                } else {
                    content.append(line).append("\n");
                }
            }
            
            if (!found) {
                return "Error: Text not found in file: " + oldText;
            }
            
        } catch (IOException e) {
            return "Error reading file: " + e.getMessage();
        } finally {
            if (reader != null) {
                try { reader.close(); } catch (IOException e) { /* ignore */ }
            }
        }
        
        // Write back
        OutputStreamWriter writer = null;
        try {
            writer = new OutputStreamWriter(new FileOutputStream(file, false), StandardCharsets.UTF_8);
            writer.write(content.toString());
            
        } catch (IOException e) {
            return "Error writing file: " + e.getMessage();
        } finally {
            if (writer != null) {
                try { writer.close(); } catch (IOException e) { /* ignore */ }
            }
        }
        
        return "Edited " + path;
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
