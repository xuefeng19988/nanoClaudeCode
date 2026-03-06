package webber.vsb.agent;

import webber.vsb.agent.config.Config;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.IOException;

/**
 * Main entry point for the CLI version.
 * 
 * Usage:
 *   java -Dmodel=claude-sonnet-4-20250514 -Dapi_key=sk-xxx -jar agent.jar
 * 
 * Commands:
 *   - Type your message to chat with the agent
 *   - /reset or /clear: Reset conversation
 *   - /exit or /quit or q: Exit
 *   - /help: Show help
 */
public class Main {
    
    private static final String PROMPT = "\033[36magent >> \033[0m";
    private static final String RESET = "/reset";
    private static final String CLEAR = "/clear";
    private static final String EXIT = "/exit";
    private static final String QUIT = "/quit";
    private static final String HELP = "/help";
    
    public static void main(String[] args) {
        // Load and validate configuration
        Config config = Config.getInstance();
        
        try {
            config.validate();
        } catch (IllegalStateException e) {
            System.err.println("Configuration error: " + e.getMessage());
            printUsage();
            System.exit(1);
        }
        
        // Print config (without API key)
        config.printConfig();
        
        // Print welcome message
        System.out.println("\n=== Java Claude Agent ===");
        System.out.println("Type /help for commands\n");
        
        // Create agent
        Agent agent = new Agent();
        
        // Interactive loop
        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
        
        while (true) {
            try {
                // Print prompt
                System.out.print(PROMPT);
                String input = reader.readLine();
                
                if (input == null) {
                    // EOF
                    break;
                }
                
                input = input.trim();
                
                if (input.isEmpty()) {
                    continue;
                }
                
                // Handle commands
                if (input.equalsIgnoreCase(EXIT) || 
                    input.equalsIgnoreCase(QUIT) || 
                    input.equals("q")) {
                    System.out.println("Goodbye!");
                    break;
                }
                
                if (input.equalsIgnoreCase(RESET) || 
                    input.equalsIgnoreCase(CLEAR)) {
                    agent.reset();
                    System.out.println("Conversation reset.\n");
                    continue;
                }
                
                if (input.equalsIgnoreCase(HELP)) {
                    printHelp();
                    continue;
                }
                
                // Process message
                try {
                    String response = agent.chat(input);
                    System.out.println("\n" + response + "\n");
                } catch (Exception e) {
                    System.err.println("Error: " + e.getMessage());
                    e.printStackTrace();
                }
                
            } catch (IOException e) {
                System.err.println("Error reading input: " + e.getMessage());
                break;
            }
        }
    }
    
    private static void printUsage() {
        System.out.println("\n=== Usage ===");
        System.out.println("Run with system properties:");
        System.out.println("  java -Dmodel=MODEL -Dapi_key=KEY -jar agent.jar");
        System.out.println("\nRequired parameters:");
        System.out.println("  -Dmodel        Model ID (e.g., claude-sonnet-4-20250514)");
        System.out.println("  -Dapi_key      API Key");
        System.out.println("\nOptional parameters:");
        System.out.println("  -Dbase_url     API URL (default: https://api.anthropic.com)");
        System.out.println("  -Dproxy_host  Proxy host (default: 127.0.0.1)");
        System.out.println("  -Dproxy_port  Proxy port (default: 10809)");
        System.out.println("  -Dworkdir     Working directory");
        System.out.println("\nExample:");
        System.out.println("  java -Dmodel=claude-sonnet-4-20250514 \\");
        System.out.println("         -Dapi_key=sk-xxx \\");
        System.out.println("         -Dbase_url=https://api.anthropic.com \\");
        System.out.println("         -jar agent.jar");
    }
    
    private static void printHelp() {
        System.out.println("\n=== Commands ===");
        System.out.println("  /reset  - Reset conversation");
        System.out.println("  /exit   - Exit");
        System.out.println("  /help   - Show this help");
    }
}
