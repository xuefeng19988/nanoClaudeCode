#!/bin/bash
#
# Java Claude Agent - Simple Deployment Script
# =============================================
# Original deployment script with basic functionality
#

echo "==============================================="
echo "Java Claude Agent - One-Click Deployment"
echo "==============================================="
echo

# Configuration
JDK_PATH="D:/trae/nanoClaudeCode/jdk-17"
MAVEN_PATH="D:/trae/nanoClaudeCode/apache-maven-3.9.6"
TOMCAT_PATH="D:/trae/nanoClaudeCode/apache-tomcat-9.0.83"
WAR_FILE="target/agent.war"

echo "Configuration:"
echo "  JDK:     $JDK_PATH"
echo "  Maven:   $MAVEN_PATH"
echo "  Tomcat:  $TOMCAT_PATH"
echo

# Step 1: Check Java
echo "1. Checking Java installation..."
if [ ! -f "$JDK_PATH/bin/java" ]; then
    echo "ERROR: Java not found at $JDK_PATH"
    exit 1
fi
"$JDK_PATH/bin/java" -version
if [ $? -ne 0 ]; then
    echo "ERROR: Java not working"
    exit 1
fi
echo "✓ Java OK"
echo

# Step 2: Check Maven
echo "2. Checking Maven installation..."
if [ ! -f "$MAVEN_PATH/bin/mvn" ]; then
    echo "ERROR: Maven not found at $MAVEN_PATH"
    exit 1
fi
echo "✓ Maven found"
echo

# Step 3: Set environment
echo "3. Setting up environment..."
export JAVA_HOME="$JDK_PATH"
export MAVEN_HOME="$MAVEN_PATH"
export PATH="$JAVA_HOME/bin:$MAVEN_HOME/bin:$PATH"
echo "✓ Environment set"
echo

# Step 4: Build with Maven
echo "4. Building project with Maven..."
echo "   This will clean, compile, and package the project..."
echo

"$MAVEN_HOME/bin/mvn" clean package -DskipTests
BUILD_RESULT=$?

if [ $BUILD_RESULT -ne 0 ]; then
    echo
    echo "❌ MAVEN BUILD FAILED!"
    echo "   Please check the error messages above."
    echo "   Common issues:"
    echo "   - Network connectivity for downloading dependencies"
    echo "   - Java version compatibility"
    echo "   - Disk space or permissions"
    exit 1
fi

echo
echo "✓ Build successful!"
echo

# Step 5: Verify WAR file
echo "5. Verifying WAR file..."
if [ ! -f "$WAR_FILE" ]; then
    echo "ERROR: WAR file not found at $WAR_FILE"
    exit 1
fi

# Check if WAR contains required directories
echo "   Checking WAR contents..."
jar tf "$WAR_FILE" | grep -q "WEB-INF/lib/" 
if [ $? -ne 0 ]; then
    echo "WARNING: WAR file might not contain dependency JARs"
    echo "   Checking in detail..."
    jar tf "$WAR_FILE" | head -20
fi

WAR_SIZE=$(du -h "$WAR_FILE" | cut -f1)
echo "   WAR file size: $WAR_SIZE"
echo "   WAR file location: $(pwd)/$WAR_FILE"
echo "✓ WAR file verified"
echo

# Step 6: Deploy to Tomcat
echo "6. Deploying to Tomcat..."
if [ ! -d "$TOMCAT_PATH/webapps" ]; then
    echo "ERROR: Tomcat webapps directory not found at $TOMCAT_PATH/webapps"
    echo "   Please check Tomcat installation"
    exit 1
fi

echo "   Stopping Tomcat (if running)..."
"$TOMCAT_PATH/bin/shutdown.bat" 2>/dev/null || true
sleep 2

echo "   Removing previous deployment..."
rm -rf "$TOMCAT_PATH/webapps/agent" "$TOMCAT_PATH/webapps/agent.war" 2>/dev/null || true

echo "   Copying new WAR file..."
cp -f "$WAR_FILE" "$TOMCAT_PATH/webapps/"
if [ $? -ne 0 ]; then
    echo "ERROR: Failed to copy WAR file to Tomcat"
    exit 1
fi

echo "✓ Deployment completed!"
echo

# Step 7: Configure working directory and logs
echo "7. Configuring working directory and logs..."

# Determine project directory
PROJECT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
WORK_DIR="$PROJECT_DIR"
echo "   Working directory: $WORK_DIR"

# Ensure log and token files exist
if [ ! -f "$WORK_DIR/error.log" ]; then
    echo "   Creating error.log..."
    echo "[$(date '+%Y-%m-%d %H:%M:%S')] [INFO] Log file created by deployment script" > "$WORK_DIR/error.log"
else
    echo "   error.log already exists"
fi

if [ ! -f "$WORK_DIR/Token.md" ]; then
    echo "   Creating Token.md..."
    echo "# Token Usage Report" > "$WORK_DIR/Token.md"
    echo "" >> "$WORK_DIR/Token.md"
    echo "Generated: $(date '+%Y-%m-%d %H:%M:%S')" >> "$WORK_DIR/Token.md"
    echo "" >> "$WORK_DIR/Token.md"
    echo "## Summary" >> "$WORK_DIR/Token.md"
    echo "" >> "$WORK_DIR/Token.md"
    echo "| Metric | Value |" >> "$WORK_DIR/Token.md"
    echo "|--------|-------|" >> "$WORK_DIR/Token.md"
    echo "| API Calls | 0 |" >> "$WORK_DIR/Token.md"
    echo "| Total Prompt Tokens | 0 |" >> "$WORK_DIR/Token.md"
    echo "| Total Completion Tokens | 0 |" >> "$WORK_DIR/Token.md"
    echo "| **Total Tokens** | **0** |" >> "$WORK_DIR/Token.md"
else
    echo "   Token.md already exists"
fi

# Update config.properties with workdir setting
CONFIG_FILE="$PROJECT_DIR/config.properties"
TOMCAT_CONFIG_FILE="$TOMCAT_PATH/bin/config.properties"
if [ -f "$CONFIG_FILE" ]; then
    echo "   Updating config.properties with workdir..."
    # Update or add workdir setting
    if grep -q "^workdir=" "$CONFIG_FILE"; then
        sed -i "s|^workdir=.*|workdir=$WORK_DIR|" "$CONFIG_FILE"
    else
        echo "workdir=$WORK_DIR" >> "$CONFIG_FILE"
    fi
    # Copy to Tomcat bin directory
    cp -f "$CONFIG_FILE" "$TOMCAT_CONFIG_FILE"
    echo "   Config file updated and copied to Tomcat bin directory"
else
    echo "   Warning: config.properties not found in project"
    echo "   Creating basic config.properties..."
    echo "# Java Claude Agent Configuration" > "$CONFIG_FILE"
    echo "api_key=your-api-key-here" >> "$CONFIG_FILE"
    echo "model=claude-sonnet-4-20250514" >> "$CONFIG_FILE"
    echo "workdir=$WORK_DIR" >> "$CONFIG_FILE"
    cp -f "$CONFIG_FILE" "$TOMCAT_CONFIG_FILE"
fi

echo "✓ Configuration completed!"
echo

# Step 8: Display next steps
echo "==============================================="
echo "DEPLOYMENT SUCCESSFUL!"
echo "==============================================="
echo
echo "Next steps:"
echo "1. Start Tomcat:"
echo "   \"$TOMCAT_PATH/bin/startup.bat\""
echo
echo "2. Wait a few seconds for Tomcat to deploy the application"
echo
echo "3. Access the application:"
echo "   http://localhost:8080/agent/"
echo
echo "4. To stop Tomcat:"
echo "   \"$TOMCAT_PATH/bin/shutdown.bat\""
echo
echo "5. Check Tomcat logs (if needed):"
echo "   $TOMCAT_PATH/logs/"
echo
echo "==============================================="
echo "Deployment finished at: $(date)"
echo "==============================================="