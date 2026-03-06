package webber.vsb.agent.tools;

import webber.vsb.agent.config.Config;
import webber.vsb.agent.util.Logger;
import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

/**
 * BashTool - Execute shell commands.
 * 
 * Security: Blocks dangerous commands.
 */
public class BashTool implements Tool {
    
    private static final String[] DANGEROUS_PATTERNS = {
        "rm -rf /", "sudo", "shutdown", "reboot", 
        "> /dev/", "mkfs", "dd if=", ":(){:|:&};:"
    };
    
    private final String workDir;
    
    public BashTool() {
        this.workDir = Config.getInstance().getWorkDir();
    }
    
    @Override
    public String getName() {
        return "bash";
    }
    
    @Override
    public String getDescription() {
        return "Run a shell command in the working directory.";
    }
    
    @Override
    public Map<String, Object> getInputSchema() {
        Map<String, Object> schema = new HashMap<String, Object>();
        schema.put("type", "object");
        
        Map<String, Object> properties = new HashMap<String, Object>();
        properties.put("command", createStringSchema("The shell command to execute"));
        
        schema.put("properties", properties);
        List<String> required = new ArrayList<String>();
        required.add("command");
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
        Object commandObj = input.get("command");
        if (commandObj == null) {
            return "Error: command is required";
        }
        
        String command = commandObj.toString();
        
        // Security check
        if (isDangerous(command)) {
            return "Error: Dangerous command blocked for security reasons";
        }
        
        try {
            // Execute command
            ProcessBuilder pb = new ProcessBuilder();
            // Use cmd.exe on Windows, sh on Unix
            if (System.getProperty("os.name").toLowerCase().contains("windows")) {
                pb.command("cmd.exe", "/c", command);
            } else {
                pb.command("bash", "-c", command);
            }
            pb.directory(new File(workDir));
            pb.redirectErrorStream(true);
            
            Process process = pb.start();
            
            // Read output
            StringBuilder output = new StringBuilder();
            Charset charset = StandardCharsets.UTF_8;
            if (System.getProperty("os.name").toLowerCase().contains("windows")) {
                charset = Charset.defaultCharset();
            }
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream(), charset))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    output.append(line).append("\n");
                    Logger.getInstance().logToolStream(getName(), line);
                }
            }
            
            // Wait for completion (with timeout)
            boolean finished = process.waitFor(120, java.util.concurrent.TimeUnit.SECONDS);
            if (!finished) {
                process.destroy();
                return "Error: Command timed out (120s)";
            }
            
            int exitCode = process.exitValue();
            String result = output.toString().trim();
            
            if (result.isEmpty()) {
                result = "(no output)";
            }
            
            // Add exit code if non-zero
            if (exitCode != 0) {
                result = "[Exit code: " + exitCode + "]\n" + result;
            }
            
            // Truncate long output
            if (result.length() > 50000) {
                result = result.substring(0, 50000) + "\n... (truncated)";
            }
            
            return result;
            
        } catch (Exception e) {
            return "Error executing command: " + e.getMessage();
        }
    }
    
    private boolean isDangerous(String command) {
        String lower = command.toLowerCase();
        for (String pattern : DANGEROUS_PATTERNS) {
            if (lower.contains(pattern.toLowerCase())) {
                return true;
            }
        }
        return false;
    }
}
