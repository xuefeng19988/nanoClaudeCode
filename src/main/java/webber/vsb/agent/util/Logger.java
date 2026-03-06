package webber.vsb.agent.util;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.text.SimpleDateFormat;
import java.util.Date;
import webber.vsb.agent.config.Config;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

/**
 * Logger - Simple file logger that writes to mylog.log
 * 
 * Logs are written with timestamps and can be analyzed later.
 */
public class Logger {
    
    private static final String LOG_FILE = "mylog.log";
    private static final String LOG_DIR = "logs";
    private static Logger instance;
    private String logFilePath;
    private final SimpleDateFormat dateFormat;
    
    private Logger() {
        // Use working directory from config
        String rootDir = Config.getInstance().getWorkDir();
        File logsDir = new File(rootDir, LOG_DIR);
        if (!logsDir.exists()) {
            logsDir.mkdirs();
        }
        File legacyFile = new File(rootDir, LOG_FILE);
        File legacyInCodeLogs = new File(new File(new File(rootDir, "code"), LOG_DIR), LOG_FILE);
        File targetFile = new File(logsDir, LOG_FILE);
        if (legacyFile.exists() && !targetFile.exists()) {
            legacyFile.renameTo(targetFile);
        }
        if (legacyInCodeLogs.exists() && !targetFile.exists()) {
            legacyInCodeLogs.renameTo(targetFile);
        }
        this.logFilePath = targetFile.getAbsolutePath();
        this.dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        
        // Ensure log file exists and write startup message
        try {
            File file = new File(logFilePath);
            if (!file.exists()) {
                if (file.getParentFile() != null && !file.getParentFile().exists()) {
                    file.getParentFile().mkdirs();
                }
                file.createNewFile();
            }
            byte[] existing = Files.readAllBytes(file.toPath());
            if (existing.length > 0) {
                String content = new String(existing, StandardCharsets.UTF_8);
                if (content.contains("\uFFFD")) {
                    Files.write(file.toPath(), new byte[0]);
                }
            }
            writeToFile(String.format("[%s] [INFO] Logger initialized at %s", 
                dateFormat.format(new Date()), logFilePath));
        } catch (IOException e) {
            System.err.println("Failed to initialize logger: " + e.getMessage());
        }
    }
    
    /**
     * Get singleton instance
     */
    public static synchronized Logger getInstance() {
        if (instance == null) {
            instance = new Logger();
        }
        return instance;
    }
    
    /**
     * Initialize with custom log file path
     */
    public static synchronized Logger init(String logFilePath) {
        instance = new Logger();
        instance.logFilePath = logFilePath;
        return instance;
    }
    
    /**
     * Log info message
     */
    public void info(String message) {
        log("INFO", message);
    }
    
    /**
     * Log warning message
     */
    public void warn(String message) {
        log("WARN", message);
    }
    
    /**
     * Log error message
     */
    public void error(String message) {
        log("ERROR", message);
    }
    
    /**
     * Log error with exception
     */
    public void error(String message, Throwable t) {
        StringBuilder sb = new StringBuilder();
        sb.append(message);
        if (t != null) {
            sb.append("\nException: ").append(t.getClass().getName());
            sb.append("\nMessage: ").append(t.getMessage());
            sb.append("\nStack trace:");
            StackTraceElement[] stackTrace = t.getStackTrace();
            for (StackTraceElement element : stackTrace) {
                sb.append("\n  at ").append(element);
            }
        }
        log("ERROR", sb.toString());
    }
    
    /**
     * Log debug message
     */
    public void debug(String message) {
        log("DEBUG", message);
    }
    
    /**
     * Log tool execution
     */
    public void logTool(String toolName, String input, String output, long durationMs) {
        StringBuilder sb = new StringBuilder();
        sb.append("TOOL_EXECUTION\n");
        sb.append("  Tool: ").append(toolName).append("\n");
        sb.append("  Input: ").append(input).append("\n");
        sb.append("  Output: ").append(output.length() > 500 ? output.substring(0, 500) + "..." : output).append("\n");
        sb.append("  Duration: ").append(durationMs).append("ms");
        log("TOOL", sb.toString());
    }

    public void logToolStream(String toolName, String line) {
        StringBuilder sb = new StringBuilder();
        sb.append("TOOL_STREAM\n");
        sb.append("  Tool: ").append(toolName).append("\n");
        sb.append("  Output: ").append(line);
        log("TOOL", sb.toString());
    }
    
    /**
     * Log API call
     */
    public void logApi(String model, int promptTokens, int completionTokens, int totalTokens, long durationMs) {
        StringBuilder sb = new StringBuilder();
        sb.append("API_CALL\n");
        sb.append("  Model: ").append(model).append("\n");
        sb.append("  Prompt Tokens: ").append(promptTokens).append("\n");
        sb.append("  Completion Tokens: ").append(completionTokens).append("\n");
        sb.append("  Total Tokens: ").append(totalTokens).append("\n");
        sb.append("  Duration: ").append(durationMs).append("ms");
        log("API", sb.toString());
    }
    
    /**
     * Core logging method
     */
    private void log(String level, String message) {
        String timestamp = dateFormat.format(new Date());
        String logLine = String.format("[%s] [%s] %s", timestamp, level, message);
        
        // Print to console
        System.out.println(logLine);
        
        // Write to file
        writeToFile(logLine);
    }
    
    /**
     * Write log line to file
     */
    private synchronized void writeToFile(String logLine) {
        OutputStreamWriter writer = null;
        try {
            File logFile = new File(logFilePath);
            
            // Create file if doesn't exist
            if (!logFile.exists()) {
                logFile.createNewFile();
            }
            
            writer = new OutputStreamWriter(new FileOutputStream(logFile, true), StandardCharsets.UTF_8);
            writer.write(logLine);
            writer.write(System.lineSeparator());
            
        } catch (IOException e) {
            System.err.println("Failed to write to log file: " + e.getMessage());
        } finally {
            if (writer != null) {
                try { writer.close(); } catch (IOException e) { }
            }
        }
    }
    
    /**
     * Get log file path
     */
    public String getLogFilePath() {
        return logFilePath;
    }
    
    /**
     * Clear log file
     */
    public void clear() {
        File logFile = new File(logFilePath);
        if (logFile.exists()) {
            logFile.delete();
        }
    }
}
