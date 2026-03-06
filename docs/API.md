# API 文档

## REST API 端点

基础 URL: `/agent/api`

### POST /api/chat

向代理发送消息。

**请求:**
```json
{
  "message": "你好，帮我写一个Hello World程序",
  "sessionId": "可选的会话ID"
}
```

**响应:**
```json
{
  "success": true,
  "sessionId": "abc123",
  "response": "好的！我来帮你写一个Hello World程序..."
}
```

**错误响应:**
```json
{
  "success": false,
  "error": "Message is required"
}
```

---

### POST /api/reset

重置对话会话。

**请求:**
```json
{
  "sessionId": "可选的会话ID"
}
```

**响应:**
```json
{
  "success": true,
  "sessionId": "abc123",
  "message": "Conversation reset"
}
```

---

### GET /api/config

获取当前配置（不包含敏感数据）。

**响应:**
```json
{
  "model": "claude-sonnet-4-20250514",
  "baseUrl": "https://api.anthropic.com",
  "hasProxy": true,
  "proxyHost": "127.0.0.1",
  "proxyPort": 10809
}
```

---

### GET /api/models

获取已保存的模型配置列表。

**响应:**
```json
{
  "success": true,
  "models": ["my-claude", "deepseek-model"]
}
```

---

### POST /api/models/save

保存新的模型配置。

**请求:**
```json
{
  "name": "配置名称",
  "model": "deepseek-chat",
  "apiKey": "sk-xxx",
  "baseUrl": "https://api.deepseek.com/v1",
  "proxyHost": "127.0.0.1",
  "proxyPort": 10809
}
```

**响应:**
```json
{
  "success": true,
  "message": "Model saved successfully"
}
```

---

### POST /api/models/switch

切换到另一个模型配置。

**请求:**
```json
{
  "name": "配置名称"
}
```

**响应:**
```json
{
  "success": true,
  "message": "Model switched to: 配置名称"
}
```

---

### DELETE /api/models/{name}

删除模型配置。

**响应:**
```json
{
  "success": true,
  "message": "Model deleted"
}
```

---

### GET /api/logs

获取应用程序日志。

**响应:**
```json
{
  "success": true,
  "logs": "[2026-02-27 10:00:00] [INFO] Application started..."
}
```

---

### GET /api/tokens

获取 Token 使用统计。

**响应:**
```json
{
  "success": true,
  "totalInputTokens": 1500,
  "totalOutputTokens": 3000,
  "totalTokens": 4500,
  "totalCost": 0.025,
  "content": "# Token Usage Report\n\n..."
}
```

---

### GET /api/schedule

获取定时计划列表。

**响应:**
```json
{
  "success": true,
  "schedules": [
    {
      "id": "schedule-1700000000000-0",
      "name": "日报汇总",
      "scheduleType": "cron",
      "cron": "0 9 * * *",
      "intervalSeconds": 0,
      "message": "生成日报",
      "enabled": true,
      "sessionId": "schedule-日报",
      "createdAt": 1700000000000,
      "updatedAt": 1700000000000,
      "lastRunAt": 0,
      "nextRunAt": 1700003600000
    }
  ]
}
```

---

### POST /api/schedule

创建或更新定时计划。

**请求:**
```json
{
  "id": "可选，更新时填写",
  "name": "日报汇总",
  "scheduleType": "cron",
  "cron": "0 9 * * *",
  "intervalSeconds": 0,
  "message": "生成日报",
  "enabled": true,
  "sessionId": "可选"
}
```

**响应:**
```json
{
  "success": true,
  "schedule": {
    "id": "schedule-1700000000000-0",
    "name": "日报汇总"
  }
}
```

---

### POST /api/schedule/run/{id}

手动触发定时计划执行。

**响应:**
```json
{
  "success": true,
  "schedule": {
    "id": "schedule-1700000000000-0"
  }
}
```

---

### DELETE /api/schedule/{id}

删除定时计划。

**响应:**
```json
{
  "success": true,
  "removed": {
    "id": "schedule-1700000000000-0"
  }
}
```

---

## Java API

### Agent 类

```java
import webber.vsb.agent.Agent;

// 创建代理
Agent agent = new Agent();

// 发送消息
String response = agent.chat("你好！");

// 重置对话
agent.reset();

// 获取对话历史
List<Message> history = agent.getMessages();
```

### ToolRegistry 类

```java
import webber.vsb.agent.tools.ToolRegistry;
import webber.vsb.agent.tools.Tool;

// 获取注册表
ToolRegistry registry = agent.getToolRegistry();

// 注册自定义工具
registry.register(new MyCustomTool());

// 直接执行工具
String result = registry.execute("tool_name", inputMap);

// 获取可用工具
List<Map<String, Object>> tools = registry.getToolsAsList();
```

### Config 类

```java
import webber.vsb.agent.config.Config;

// 获取配置
Config config = Config.getInstance();

// 获取值
String model = config.getModel();
String apiKey = config.getApiKey();
String baseUrl = config.getBaseUrl();
boolean hasProxy = config.hasProxy();
String proxyHost = config.getProxyHost();
int proxyPort = config.getProxyPort();
int maxTokens = config.getMaxTokens();
int timeout = config.getTimeout();
String workDir = config.getWorkDir();

// 验证配置
config.validate();
```

---

## 可用工具

### bash

运行 Shell 命令。

**输入:**
```json
{
  "command": "ls -la"
}
```

---

### read_file

读取文件内容。

**输入:**
```json
{
  "path": "README.md",
  "limit": 100
}
```

---

### write_file

写入内容到文件。

**输入:**
```json
{
  "path": "hello.txt",
  "content": "Hello World!"
}
```

---

### edit_file

通过替换文本来编辑文件。

**输入:**
```json
{
  "path": "hello.txt",
  "old_text": "Hello",
  "new_text": "Hello World"
}
```

---

## 错误代码

| 代码 | 描述 |
------|-------------|
| 400 | 错误请求 - 缺少必需参数 |
| 404 | 未找到 - 端点不存在 |
| 500 | 服务器内部错误 - 服务器错误 |
