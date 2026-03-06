package webber.vsb.agent.web;

import javax.servlet.ServletContext;
import javax.servlet.ServletContextEvent;
import javax.servlet.ServletRegistration;

import webber.vsb.agent.config.Config;

/**
 * Web Application Initializer.
 * 
 * This replaces web.xml for Servlet 3.0+ containers (Tomcat 7+, Jetty 9+).
 */
public class WebInitializer implements javax.servlet.ServletContextListener {
    
    @Override
    public void contextInitialized(ServletContextEvent sce) {
        ServletContext context = sce.getServletContext();
        
        // Initialize configuration
        try {
            Config config = Config.getInstance();
            config.printConfig();
            System.out.println("Java Claude Agent Config initialized");
        } catch (Exception e) {
            System.err.println("Warning: Config validation failed: " + e.getMessage());
        }
        
        // Servlet registration is handled by web.xml
        System.out.println("Java Claude Agent Web API initialized (via web.xml)");
    }
    
    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        System.out.println("Java Claude Agent Web API shutdown");
    }
}
