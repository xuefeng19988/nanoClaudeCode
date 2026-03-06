# Java Claude Agent - PowerShell Deployment Script

$ErrorActionPreference = "Stop"

# Configuration
$PROJECT_ROOT = "D:\trae\nanoClaudeCode"
$JDK_PATH = "$PROJECT_ROOT\jdk-17"
$MAVEN_PATH = "$PROJECT_ROOT\apache-maven-3.9.6"
$TOMCAT_PATH = "$PROJECT_ROOT\apache-tomcat-9.0.83"
$WAR_SOURCE = "$PROJECT_ROOT\target\agent.war"
$WAR_DEST = "$TOMCAT_PATH\webapps\agent.war"

Write-Host "==============================================="
Write-Host "Java Claude Agent - Deployment Script"
Write-Host "==============================================="
Write-Host ""

# 1. Setup Environment
Write-Host "1. Setting up environment..."
$env:JAVA_HOME = $JDK_PATH
$env:PATH = "$JDK_PATH\bin;$MAVEN_PATH\bin;$env:PATH"
Write-Host "   JAVA_HOME: $env:JAVA_HOME"
Write-Host "   MAVEN_HOME: $MAVEN_PATH"
Write-Host "   Path updated."
Write-Host ""

# 2. Build Project
Write-Host "2. Building project with Maven..."
# Use call operator & for commands
& mvn clean package -DskipTests
if ($LASTEXITCODE -ne 0) {
    Write-Error "Maven build failed!"
}
Write-Host "   Build successful."
Write-Host ""

# 3. Stop Tomcat
Write-Host "3. Stopping Tomcat..."
$tomcatBin = "$TOMCAT_PATH\bin"
if (Test-Path "$tomcatBin\shutdown.bat") {
    # Try graceful shutdown
    & "$tomcatBin\shutdown.bat"
    Start-Sleep -Seconds 5
}

# Force kill java processes running tomcat if still alive (optional, but good for clean deploy)
# For now, rely on shutdown or user manual stop.
Write-Host "   Tomcat stopped (hopefully)."
Write-Host ""

# 4. Deploy WAR
Write-Host "4. Deploying WAR file..."
if (Test-Path $WAR_SOURCE) {
    # Remove existing deployment
    if (Test-Path "$TOMCAT_PATH\webapps\agent") {
        Remove-Item -Recurse -Force "$TOMCAT_PATH\webapps\agent"
    }
    if (Test-Path $WAR_DEST) {
        Remove-Item -Force $WAR_DEST
    }
    
    Copy-Item -Path $WAR_SOURCE -Destination $WAR_DEST
    Write-Host "   WAR file copied to webapps."
} else {
    Write-Error "WAR file not found at $WAR_SOURCE"
}
Write-Host ""

# 5. Start Tomcat
Write-Host "5. Starting Tomcat..."
# We use Start-Process to run it in a new window or background, 
# but for Agent context, maybe we just print the command to run.
Write-Host "   Deployment ready."
Write-Host "   Run '$tomcatBin\catalina.bat run' to start the server."
Write-Host "==============================================="

$releaseRoot = "$PROJECT_ROOT\releases"
if (-not (Test-Path $releaseRoot)) { New-Item -ItemType Directory -Path $releaseRoot | Out-Null }
$distRoot = "$releaseRoot\agent"
if (-not (Test-Path $distRoot)) { New-Item -ItemType Directory -Path $distRoot | Out-Null }
if (-not (Test-Path "$distRoot\jdk-17") -and (Test-Path $JDK_PATH)) { Copy-Item -Recurse -Force $JDK_PATH "$distRoot\jdk-17" }
if (-not (Test-Path "$distRoot\apache-tomcat-9.0.83") -and (Test-Path $TOMCAT_PATH)) { Copy-Item -Recurse -Force $TOMCAT_PATH "$distRoot\apache-tomcat-9.0.83" }
if (Test-Path $WAR_SOURCE) {
    $distWebapps = "$distRoot\apache-tomcat-9.0.83\webapps"
    if (-not (Test-Path $distWebapps)) { New-Item -ItemType Directory -Path $distWebapps | Out-Null }
    if (Test-Path "$distWebapps\agent") { Remove-Item -Recurse -Force "$distWebapps\agent" }
    if (Test-Path "$distWebapps\agent.war") { Remove-Item -Force "$distWebapps\agent.war" }
    Copy-Item -Force $WAR_SOURCE "$distWebapps\agent.war"
}
$confSourceDir = "$PROJECT_ROOT\conf"
$confDestDir = "$distRoot\conf"
if (-not (Test-Path $confDestDir)) { New-Item -ItemType Directory -Path $confDestDir | Out-Null }
if (Test-Path $confSourceDir) {
    Copy-Item -Force "$confSourceDir\skills.json" "$confDestDir\skills.json" -ErrorAction SilentlyContinue
    Copy-Item -Force "$confSourceDir\Memory.md" "$confDestDir\Memory.md" -ErrorAction SilentlyContinue
}
$distConfigProps = "$confDestDir\config.properties"
if (-not (Test-Path $distConfigProps)) {
    $propsContent = @'
# Agent Configuration

# --- Model Selection ---
# Claude (Default)
#model=claude-3-5-sonnet-20240620
#base_url=https://api.anthropic.com

# Alibaba Cloud Qwen (DashScope)
#model=qwen3.5-plus
#base_url=https://coding.dashscope.aliyuncs.com/v1

# OpenAI
#model=gpt-4o
#base_url=https://api.openai.com/v1

# --- API Key (Required) ---
#api_key=sk-your-key-here

# --- Other Settings ---
#timeout=600
#max_tokens=4096
#proxy_host=127.0.0.1
#proxy_port=10809
'@
    Set-Content -Path $distConfigProps -Value $propsContent -Encoding UTF8
}
$configFile = "$distRoot\config.ps1"
if (-not (Test-Path $configFile)) {
    Set-Content -Path $configFile -Value @(
        '$Port = 18080',
        '$WorkDir = $PSScriptRoot',
        '$ShutdownPort = 9005',
        '$AjpPort = 9009'
    ) -Encoding UTF8
}
$startFile = "$distRoot\start.ps1"
if ($true) {
    $startContent = @'
$ErrorActionPreference = "Stop"
$root = Split-Path -Parent $PSScriptRoot
$jdkSrc = Join-Path $root "jdk-17"
$jdkDst = Join-Path $PSScriptRoot "jdk-17"
if (!(Test-Path $jdkDst) -and (Test-Path $jdkSrc)) { Copy-Item -Recurse -Force $jdkSrc $jdkDst }
$tomSrc = Join-Path $root "apache-tomcat-9.0.83"
$tomDst = Join-Path $PSScriptRoot "apache-tomcat-9.0.83"
if (!(Test-Path $tomDst) -and (Test-Path $tomSrc)) { Copy-Item -Recurse -Force $tomSrc $tomDst }
$mavSrc = Join-Path $root "apache-maven-3.9.6"
$mavDst = Join-Path $PSScriptRoot "apache-maven-3.9.6"
if (!(Test-Path $mavDst) -and (Test-Path $mavSrc)) { Copy-Item -Recurse -Force $mavSrc $mavDst }
$warSrc = Join-Path $root "target\agent.war"
$warDstDir = Join-Path $tomDst "webapps"
$warDst = Join-Path $warDstDir "agent.war"
if (Test-Path $warSrc) {
  if (!(Test-Path $warDstDir)) { New-Item -ItemType Directory -Path $warDstDir | Out-Null }
  if (Test-Path (Join-Path $warDstDir "agent")) { Remove-Item -Recurse -Force (Join-Path $warDstDir "agent") }
  if (Test-Path $warDst) { Remove-Item -Force $warDst }
  Copy-Item -Force $warSrc $warDst
}
$configFile = Join-Path $PSScriptRoot "config.ps1"
if (Test-Path $configFile) { . $configFile }
if (-not (Get-Variable -Name Port -Scope Script -ErrorAction SilentlyContinue)) { $Port = 18080 }
if (-not (Get-Variable -Name WorkDir -Scope Script -ErrorAction SilentlyContinue)) { $WorkDir = $PSScriptRoot }
if (-not (Get-Variable -Name ShutdownPort -Scope Script -ErrorAction SilentlyContinue)) { $ShutdownPort = 9005 }
if (-not (Get-Variable -Name AjpPort -Scope Script -ErrorAction SilentlyContinue)) { $AjpPort = 9009 }

# Check for embedded Maven
$localMaven = Join-Path $PSScriptRoot "apache-maven-3.9.6"
if (Test-Path $localMaven) {
    Write-Host "Found local Maven at $localMaven"
    $env:M2_HOME = $localMaven
    $env:MAVEN_HOME = $localMaven
    $env:PATH = "$localMaven\bin;$env:PATH"
}

# Check for embedded Python
$localPython = Join-Path $PSScriptRoot "python"
if (Test-Path $localPython) {
    Write-Host "Found local Python at $localPython"
    $env:PATH = "$localPython;$localPython\Scripts;$env:PATH"
} else {
    # Check system python
    try {
        $pyVer = python --version 2>&1
        Write-Host "Using system Python: $pyVer"
    } catch {
        Write-Warning "Python not found in PATH. Some agent capabilities may be limited."
        Write-Warning "Run '.\setup-python.ps1' to install embedded Python."
    }
}

$env:JAVA_HOME = $jdkDst
$env:CATALINA_HOME = $tomDst
$env:CATALINA_BASE = $tomDst
$serverXml = Join-Path $env:CATALINA_HOME "conf\server.xml"
if (Test-Path $serverXml) {
  $content = Get-Content -Raw $serverXml
  if ($content -notmatch 'port="\$\{shutdown\.port\}"') {
    $content = $content -replace 'port="8005"', 'port="${shutdown.port}"'
  }
  if ($content -notmatch 'port="\$\{http\.port\}"') {
    $content = $content -replace 'port="8080"', 'port="${http.port}"'
  }
  if ($content -notmatch 'port="\$\{ajp\.port\}"') {
    $content = $content -replace 'port="8009"', 'port="${ajp.port}"'
  }
  Set-Content -Path $serverXml -Value $content -Encoding UTF8
}
$workDir = $WorkDir
if (-not $workDir -or $workDir.Trim().Length -eq 0) { $workDir = (Get-Location).Path }
if (!(Test-Path $workDir)) { New-Item -ItemType Directory -Force -Path $workDir | Out-Null }
$confDir = Join-Path $workDir "conf"
if (!(Test-Path $confDir)) { New-Item -ItemType Directory -Force -Path $confDir | Out-Null }

$legacySkills = Join-Path $workDir "skills.json"
$legacyConfig = Join-Path $workDir "config.properties"
$legacyMemory = Join-Path $workDir "Memory.md"
if (Test-Path $legacySkills) { Move-Item -Force $legacySkills (Join-Path $confDir "skills.json") }
if (Test-Path $legacyConfig) { Move-Item -Force $legacyConfig (Join-Path $confDir "config.properties") }
if (Test-Path $legacyMemory) { Move-Item -Force $legacyMemory (Join-Path $confDir "Memory.md") }

$packedConfDir = Join-Path $PSScriptRoot "conf"
if (Test-Path $packedConfDir) {
  $packedSkills = Join-Path $packedConfDir "skills.json"
  $packedConfig = Join-Path $packedConfDir "config.properties"
  $packedMemory = Join-Path $packedConfDir "Memory.md"
  $targetSkills = Join-Path $confDir "skills.json"
  $targetConfig = Join-Path $confDir "config.properties"
  $targetMemory = Join-Path $confDir "Memory.md"
  if ((Test-Path $packedSkills) -and !(Test-Path $targetSkills)) { Copy-Item -Force $packedSkills $targetSkills }
  if ((Test-Path $packedConfig) -and !(Test-Path $targetConfig)) { Copy-Item -Force $packedConfig $targetConfig }
  if ((Test-Path $packedMemory) -and !(Test-Path $targetMemory)) { Copy-Item -Force $packedMemory $targetMemory }
}
$setenvBat = Join-Path $tomDst "bin\setenv.bat"
$setenv = @(
  "set ""JAVA_HOME=$jdkDst""",
  "set ""CATALINA_HOME=$tomDst""",
  "set ""CATALINA_BASE=$tomDst""",
  "set ""JAVA_OPTS=%JAVA_OPTS% -Dhttp.port=$Port -Dshutdown.port=$ShutdownPort -Dajp.port=$AjpPort -Dworkdir=$workDir -Dtimeout=$Timeout -Dproxy_host= -Dproxy_port=0""",
  "set ""CATALINA_OPTS=%CATALINA_OPTS% -Dworkdir=$workDir""",
  "exit /b 0"
) -join "`r`n"
[System.IO.File]::WriteAllText($setenvBat, $setenv, (New-Object System.Text.UTF8Encoding($false)))
& (Join-Path $tomDst "bin\catalina.bat") run
'@
    Set-Content -Path $startFile -Value $startContent -Encoding UTF8
}

$setupPyFile = "$distRoot\setup-python.ps1"
if (-not (Test-Path $setupPyFile)) {
    $setupPyContent = @'
# Setup Embedded Python for Agent
# This script downloads and configures a standalone Python environment

$ErrorActionPreference = "Stop"
$pythonVersion = "3.11.9"
$pythonUrl = "https://www.python.org/ftp/python/$pythonVersion/python-$pythonVersion-embed-amd64.zip"
$pipUrl = "https://bootstrap.pypa.io/get-pip.py"

$installDir = Join-Path $PSScriptRoot "python"
$zipFile = Join-Path $PSScriptRoot "python.zip"
$getPipFile = Join-Path $installDir "get-pip.py"

Write-Host "Setting up Python environment..."

# 1. Download Python Embeddable
if (!(Test-Path $installDir)) {
    Write-Host "Downloading Python $pythonVersion..."
    Invoke-WebRequest -Uri $pythonUrl -OutFile $zipFile
    
    Write-Host "Extracting to $installDir..."
    Expand-Archive -Path $zipFile -DestinationPath $installDir -Force
    Remove-Item $zipFile
    
    # 2. Configure python._pth to allow pip
    # We need to uncomment 'import site' to enable pip and site-packages
    $pthFile = Get-ChildItem "$installDir\*.conda" -ErrorAction SilentlyContinue
    if (!$pthFile) { $pthFile = Get-ChildItem "$installDir\*._pth" }
    
    if ($pthFile) {
        $content = Get-Content $pthFile
        $content = $content -replace "#import site", "import site"
        Set-Content -Path $pthFile -Value $content
        Write-Host "Configured $($pthFile.Name) for pip support."
    }
} else {
    Write-Host "Python directory already exists."
}

# 3. Install pip
$pipExe = Join-Path $installDir "Scripts\pip.exe"
if (!(Test-Path $pipExe)) {
    Write-Host "Downloading get-pip.py..."
    Invoke-WebRequest -Uri $pipUrl -OutFile $getPipFile
    
    Write-Host "Installing pip..."
    $pythonExe = Join-Path $installDir "python.exe"
    & $pythonExe $getPipFile
    
    if ($LASTEXITCODE -eq 0) {
        Write-Host "Pip installed successfully."
    } else {
        Write-Error "Pip installation failed."
    }
}

Write-Host "Python setup complete."
Write-Host "You can now run '.\start.ps1' and it will use this local Python."
'@
    Set-Content -Path $setupPyFile -Value $setupPyContent -Encoding UTF8
}

$distTomcat = "$distRoot\apache-tomcat-9.0.83"
if (Test-Path "$distTomcat\bin\model-configs") { Remove-Item -Recurse -Force "$distTomcat\bin\model-configs" }
if (Test-Path "$distTomcat\logs") { Remove-Item -Recurse -Force "$distTomcat\logs" }
if (Test-Path "$distTomcat\temp") { Remove-Item -Recurse -Force "$distTomcat\temp" }
if (Test-Path "$distTomcat\work") { Remove-Item -Recurse -Force "$distTomcat\work" }
if (Test-Path "$distTomcat\webapps\agent") { Remove-Item -Recurse -Force "$distTomcat\webapps\agent" }
if (-not (Test-Path "$distTomcat\logs")) { New-Item -ItemType Directory -Path "$distTomcat\logs" | Out-Null }
if (-not (Test-Path "$distTomcat\temp")) { New-Item -ItemType Directory -Path "$distTomcat\temp" | Out-Null }
if (-not (Test-Path "$distTomcat\work")) { New-Item -ItemType Directory -Path "$distTomcat\work" | Out-Null }
Write-Host "Release prepared at $distRoot"

$releaseZip = Join-Path $releaseRoot "agent.zip"
if (Test-Path $releaseZip) { Remove-Item -Force $releaseZip }
Compress-Archive -Path $distRoot -DestinationPath $releaseZip -Force
Write-Host "Release zipped at $releaseZip"
