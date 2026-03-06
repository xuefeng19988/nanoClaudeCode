package webber.vsb.agent.util;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import webber.vsb.agent.config.Config;

/**
 * ProjectMemory - Load and manage project memory from Memory.md
 * 
 * This class loads the Memory.md file from the project root
 * and provides its content to be included in the system prompt.
 */
public class ProjectMemory {
    
    private static final String MEMORY_FILE = "Memory.md";
    private static final String LEGACY_MEMORY_FILE = "CLAUDE.md";
    
    private String memoryContent;
    
    public ProjectMemory() {
        loadMemory();
    }
    
    /**
     * Load memory file from project root
     */
    private void loadMemory() {
        String workDir = Config.getInstance().getWorkDir();
        File confDir = new File(workDir, "conf");
        if (!confDir.exists()) {
            confDir.mkdirs();
        }

        File memoryFile = new File(confDir, MEMORY_FILE);
        if (!memoryFile.exists()) {
            File legacyRootMemory = new File(workDir, MEMORY_FILE);
            File legacyRootClaude = new File(workDir, LEGACY_MEMORY_FILE);
            if (legacyRootMemory.exists()) {
                moveFile(legacyRootMemory, memoryFile);
            } else if (legacyRootClaude.exists()) {
                moveFile(legacyRootClaude, memoryFile);
            }
        }
        
        if (!memoryFile.exists()) {
            this.memoryContent = null;
            return;
        }
        
        StringBuilder content = new StringBuilder();
        BufferedReader reader = null;
        
        try {
            reader = new BufferedReader(new InputStreamReader(new FileInputStream(memoryFile), StandardCharsets.UTF_8));
            String line;
            while ((line = reader.readLine()) != null) {
                content.append(line).append("\n");
            }
            this.memoryContent = content.toString().trim();
            
            Logger.getInstance().info("Loaded project memory from " + memoryFile.getName());
            
        } catch (IOException e) {
            Logger.getInstance().warn("Failed to load memory file: " + e.getMessage());
            this.memoryContent = null;
        } finally {
            if (reader != null) {
                try { reader.close(); } catch (IOException e) { /* ignore */ }
            }
        }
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
     * Get memory content
     */
    public String getMemoryContent() {
        return memoryContent;
    }
    
    /**
     * Check if memory is available
     */
    public boolean hasMemory() {
        return memoryContent != null && !memoryContent.isEmpty();
    }
    
    /**
     * Get memory as system prompt addition
     */
    public String getSystemPromptAddition() {
        if (!hasMemory()) {
            return "";
        }
        
        return "\n\n## Project Memory\n" + memoryContent;
    }
}
