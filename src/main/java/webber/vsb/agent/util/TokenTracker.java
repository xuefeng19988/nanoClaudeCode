package webber.vsb.agent.util;

import webber.vsb.agent.config.Config;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * TokenTracker - Track token usage and costs
 * 
 * Writes token usage data under logs.
 */
public class TokenTracker {
    
    private static final String TOKEN_FILE = "Token.md";
    private static final String TOKEN_LOG = "mytoken.log";
    private static final String LOG_DIR = "logs";
    private static TokenTracker instance;
    
    private final String tokenFilePath;
    private final SimpleDateFormat dateFormat;
    
    // Running totals
    private int totalPromptTokens;
    private int totalCompletionTokens;
    private int totalTokens;
    private int apiCallCount;
    private long totalDurationMs;
    
    // Cost per 1M tokens (default for Claude Sonnet 4)
    private double promptPricePerM = 3.0;
    private double completionPricePerM = 15.0;
    
    private TokenTracker() {
        String rootDir = Config.getInstance().getWorkDir();
        if (rootDir != null && !rootDir.isEmpty()) {
            File logsDir = new File(rootDir, LOG_DIR);
            if (!logsDir.exists()) {
                logsDir.mkdirs();
            }
            File legacy = new File(rootDir, "token.log");
            File legacyInCodeLogs = new File(new File(new File(rootDir, "code"), LOG_DIR), TOKEN_LOG);
            File target = new File(logsDir, TOKEN_LOG);
            if (legacy.exists() && !target.exists()) {
                legacy.renameTo(target);
            }
            if (legacyInCodeLogs.exists() && !target.exists()) {
                legacyInCodeLogs.renameTo(target);
            }
            this.tokenFilePath = target.getAbsolutePath();
        } else {
            this.tokenFilePath = TOKEN_FILE;
        }
        this.dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
    }
    
    public static synchronized TokenTracker getInstance() {
        if (instance == null) {
            instance = new TokenTracker();
        }
        return instance;
    }
    
    public synchronized void recordApiCall(String model, int promptTokens, int completionTokens, long durationMs) {
        totalPromptTokens += promptTokens;
        totalCompletionTokens += completionTokens;
        totalTokens += (promptTokens + completionTokens);
        apiCallCount++;
        totalDurationMs += durationMs;
        
        Logger.getInstance().logApi(model, promptTokens, completionTokens, promptTokens + completionTokens, durationMs);
        updateTokenFile(model);
    }
    
    public void setPricing(double promptPricePerM, double completionPricePerM) {
        this.promptPricePerM = promptPricePerM;
        this.completionPricePerM = completionPricePerM;
    }
    
    public double calculateCost() {
        double promptCost = (totalPromptTokens / 1000000.0) * promptPricePerM;
        double completionCost = (totalCompletionTokens / 1000000.0) * completionPricePerM;
        return promptCost + completionCost;
    }
    
    private void updateTokenFile(String model) {
        OutputStreamWriter writer = null;
        try {
            writer = new OutputStreamWriter(new FileOutputStream(tokenFilePath, false), StandardCharsets.UTF_8);
            
            writer.write("# Token Usage Report\n");
            writer.write("\n");
            writer.write("Generated: " + dateFormat.format(new Date()) + "\n");
            writer.write("\n");
            writer.write("## Summary\n");
            writer.write("\n");
            writer.write("| Metric | Value |\n");
            writer.write("|--------|-------|\n");
            writer.write("| API Calls | " + apiCallCount + " |\n");
            writer.write("| Total Prompt Tokens | " + totalPromptTokens + " |\n");
            writer.write("| Total Completion Tokens | " + totalCompletionTokens + " |\n");
            writer.write("| **Total Tokens** | **" + totalTokens + "** |\n");
            writer.write("| Total Duration | " + (totalDurationMs / 1000.0) + "s |\n");
            writer.write("\n");
            writer.write("## Cost Breakdown\n");
            writer.write("\n");
            double promptCost = (totalPromptTokens / 1000000.0) * promptPricePerM;
            double completionCost = (totalCompletionTokens / 1000000.0) * completionPricePerM;
            double totalCost = promptCost + completionCost;
            writer.write("| Item | Price/M | Tokens | Cost |\n");
            writer.write("|------|---------|--------|------|\n");
            writer.write("| Prompt | $" + promptPricePerM + " | " + totalPromptTokens + " | $" + String.format("%.6f", promptCost) + " |\n");
            writer.write("| Completion | $" + completionPricePerM + " | " + totalCompletionTokens + " | $" + String.format("%.6f", completionCost) + " |\n");
            writer.write("| **Total** | | **" + totalTokens + "** | **$" + String.format("%.6f", totalCost) + "** |\n");
            writer.write("\n");
            writer.write("## Model\n");
            writer.write("\n");
            writer.write("Current Model: " + model + "\n");
            writer.write("\n");
            writer.write("## Pricing Reference\n");
            writer.write("\n");
            writer.write("| Model | Input (/1M) | Output (/1M) |\n");
            writer.write("|-------|-------------|--------------|\n");
            writer.write("| Claude Sonnet 4 | $3.00 | $15.00 |\n");
            writer.write("| Claude 3.5 Sonnet | $3.00 | $15.00 |\n");
            writer.write("| Claude 3 Opus | $15.00 | $75.00 |\n");
            writer.write("| GPT-4o | $2.50 | $10.00 |\n");
            writer.write("| GPT-3.5 Turbo | $0.50 | $1.50 |\n");
            
        } catch (IOException e) {
            System.err.println("Failed to write Token.md: " + e.getMessage());
        } finally {
            if (writer != null) {
                try { writer.close(); } catch (IOException e) { }
            }
        }
    }
    
    public synchronized Stats getStats() {
        return new Stats(apiCallCount, totalPromptTokens, totalCompletionTokens, totalTokens, totalDurationMs, calculateCost());
    }
    
    public synchronized void reset() {
        totalPromptTokens = 0;
        totalCompletionTokens = 0;
        totalTokens = 0;
        apiCallCount = 0;
        totalDurationMs = 0;
    }
    
    public static class Stats {
        public final int apiCallCount;
        public final int promptTokens;
        public final int completionTokens;
        public final int totalTokens;
        public final long durationMs;
        public final double cost;
        
        public Stats(int apiCallCount, int promptTokens, int completionTokens, int totalTokens, long durationMs, double cost) {
            this.apiCallCount = apiCallCount;
            this.promptTokens = promptTokens;
            this.completionTokens = completionTokens;
            this.totalTokens = totalTokens;
            this.durationMs = durationMs;
            this.cost = cost;
        }
    }
}
