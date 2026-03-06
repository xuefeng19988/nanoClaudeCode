# Nano Claude Code - 操作手册 (Operation Manual)

这份文档旨在指导运维人员和最终用户如何部署、运行、配置及维护 Nano Claude Code 智能体系统。

## 1. 系统部署与安装

### 1.1 环境要求
- **操作系统**: Windows (推荐), Linux, macOS
- **JDK**: Java 17 或更高版本 (如使用发布包则已包含)
- **PowerShell**: 5.1 或更高 (Windows 环境)

### 1.2 获取发布包
可以通过以下两种方式获取可运行的系统包：

#### 方式一：直接下载发布包 (Releases)
获取最新的 `releases/agent` 压缩包并解压到目标目录（如 `D:\agent`）。

#### 方式二：源码构建
如果你拥有源码，可以使用内置脚本生成发布包：
1. 打开 PowerShell 终端。
2. 运行构建脚本：
   ```powershell
   .\deploy.ps1
   ```
3. 构建完成后，发布包将位于 `releases/agent` 目录。

---

## 2. 启动与运行

### 2.1 快速启动 (Windows)
1. 进入发布目录 `releases/agent`。
2. 双击或在 PowerShell 中运行启动脚本：
   ```powershell
   .\start.ps1
   ```
3. 系统将自动启动内置 Tomcat 服务器，并打开默认浏览器访问 Web 界面。

### 2.2 自定义端口与配置
在启动前，你可以编辑 `releases/agent/config.ps1` 文件来修改运行参数：

```powershell
# 服务端口 (默认: 8080)
$Port = 9090

# Tomcat 关闭端口 (默认: 8005，避免冲突可改为 9005)
$ShutdownPort = 9005

# AJP 端口 (默认: 8009，避免冲突可改为 9009)
$AjpPort = 9009

# 工作目录 (默认: 当前脚本所在目录)
# Agent 生成的文件、日志等将存放于此
$WorkDir = "D:\MyAgentWorkDir"
```

修改后保存，再次运行 `.\start.ps1` 即可生效。

### 2.3 停止服务
- 在启动的 PowerShell 窗口中按 `Ctrl+C` 即可停止服务。
- 或者直接关闭该终端窗口。

---

## 3. 系统配置

系统支持多种配置方式，优先级从高到低：Web 界面 > 环境变量 > 配置文件。

### 3.1 Web 界面配置 (推荐)
启动后访问主页 (如 `http://localhost:9090/agent/`)，点击右上角的 **设置 (Settings)** 图标：
- **Model**: 选择或输入模型名称 (如 `claude-3-5-sonnet`, `deepseek-chat`)。
- **API Key**: 输入对应服务商的 API Key。
- **Base URL**: 模型服务的接口地址。
- **Proxy**: 配置 HTTP 代理 (Host/Port)。
- **System Prompt**: 自定义系统提示词。

配置保存后会即时生效，并持久化到工作目录下的 `config.properties` 文件。

### 3.2 配置文件 (config.properties)
统一位于工作目录下的 `conf/config.properties`。支持手动编辑：
```properties
model=deepseek-chat
api_key=sk-xxxxxxxx
base_url=https://api.deepseek.com
proxy_host=127.0.0.1
proxy_port=7890
max_tokens=4096
timeout=120
allowed_ips=127.0.0.1,localhost,192.168.1.*
```

### 3.3 访问控制 (IP 白名单)
为了安全起见，默认仅允许本机访问。如需局域网访问：
1. 在 `config.properties` 中添加或修改 `allowed_ips`。
2. 支持通配符 `*`，多个 IP 用逗号分隔。
   - 示例: `allowed_ips=127.0.0.1,192.168.1.*`

---

## 4. 技能 (Skills) 管理

系统通过 `skills.json` 加载扩展能力。

### 4.1 技能文件位置
- 默认位于工作目录下的 `skills.json`。
- 如果不存在，系统会从 `releases/agent/skills.json` 复制一份默认模板。

### 4.2 添加新技能
编辑 `skills.json`，在数组中添加新的 JSON 对象：
```json
{
  "name": "my_custom_tool",
  "category": "工具类",
  "description": "我的自定义工具描述",
  "template": "工具的使用提示词模板...",
  "enabled": true
}
```
保存后重启服务或在 Web 界面刷新即可生效（部分修改可能需要重启）。

---

## 5. 日志与监控

### 5.1 系统日志
- **Tomcat 日志**: 位于 `releases/agent/apache-tomcat-9.0.83/logs/`。
  - `catalina.out`: 标准输出日志，包含启动信息和错误堆栈。
  - `localhost_access_log`: HTTP 访问日志。

### 5.2 Agent 运行日志
- 默认位于工作目录的 `logs/` 下。
  - `mylog.log`: Agent 核心逻辑日志。
  - `mytoken.log`: Token 消耗统计日志。

---

## 6. 常见问题排查 (Troubleshooting)

### Q1: 启动时提示 "Address already in use"
**原因**: 配置的端口 (如 8080) 被其他程序占用。
**解决**: 编辑 `config.ps1` 修改 `$Port` 为其他未占用端口 (如 9090)，然后重新运行 `start.ps1`。

### Q2: 浏览器访问显示 403 Forbidden
**原因**: 访问来源 IP 不在白名单内。
**解决**: 检查 `config.properties` 中的 `allowed_ips` 设置，确保包含你的客户端 IP。

### Q3: 聊天提示 API Key 错误
**原因**: API Key 未配置或已失效。
**解决**: 在 Web 界面设置中重新输入正确的 API Key，或检查 `config.properties`。

### Q4: 中文乱码
**原因**: 系统编码或控制台编码不一致。
**解决**: 启动脚本已默认设置 UTF-8 编码。确保源文件也是 UTF-8 格式。
