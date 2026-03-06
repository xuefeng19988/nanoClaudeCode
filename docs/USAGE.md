# 使用手册

## 命令行用法

### 基本用法
```bash
java -Dmodel=claude-sonnet-4-20250514 \
     -Dapi_key=sk-xxx \
     -jar agent.war
```

### 使用代理
```bash
java -Dmodel=claude-sonnet-4-20250514 \
     -Dapi_key=sk-xxx \
     -Dproxy_host=127.0.0.1 \
     -Dproxy_port=10809 \
     -jar agent.war
```

### 使用自定义API

#### DeepSeek
```bash
java -Dmodel=deepseek-chat \
     -Dapi_key=sk-xxx \
     -Dbase_url=https://api.deepseek.com/v1 \
     -jar agent.war
```

#### Ollama 本地模型
```bash
java -Dmodel=llama2 \
     -Dapi_key=not-needed \
     -Dbase_url=http://localhost:11434/v1 \
     -Dproxy_host= \
     -Dproxy_port=0 \
     -jar agent.war
```

### 交互命令

| 命令 | 描述 |
|---------|-------------|
| `/reset` | 重置对话 |
| `/exit` | 退出 |
| `/help` | 显示帮助 |

## Web 用法

### 启动服务器

#### 方式1: 部署到 Tomcat
```bash
cp target/agent.war $CATALINA_HOME/webapps/
```

#### 方式2: 使用嵌入式 Jetty
```bash
mvn jetty:run
```

### 访问 Web 界面

浏览器打开: http://localhost:8080/agent/

## REST API

### 聊天
```bash
curl -X POST http://localhost:8080/agent/api/chat \
  -H "Content-Type: application/json" \
  -d '{"message": "你好！"}'
```

响应:
```json
{
  "success": true,
  "sessionId": "abc123",
  "response": "你好！有什么可以帮助你的吗？"
}
```

### 重置会话
```bash
curl -X POST http://localhost:8080/agent/api/reset \
  -H "Content-Type: application/json" \
  -d '{"sessionId": "abc123"}'
```

### 获取配置
```bash
curl http://localhost:8080/agent/api/config
```

响应:
```json
{
  "model": "claude-sonnet-4-20250514",
  "baseUrl": "https://api.anthropic.com",
  "hasProxy": true,
  "proxyHost": "127.0.0.1",
  "proxyPort": 10809
}
```

### 获取模型列表
```bash
curl http://localhost:8080/agent/api/models
```

### 保存模型配置
```bash
curl -X POST http://localhost:8080/agent/api/models/save \
  -H "Content-Type: application/json" \
  -d '{
    "name": "my-model",
    "model": "deepseek-chat",
    "apiKey": "sk-xxx",
    "baseUrl": "https://api.deepseek.com/v1"
  }'
```

### 切换模型
```bash
curl -X POST http://localhost:8080/agent/api/models/switch \
  -H "Content-Type: application/json" \
  -d '{"name": "my-model"}'
```

### 获取日志
```bash
curl http://localhost:8080/agent/api/logs
```

### 获取 Token 使用统计
```bash
curl http://localhost:8080/agent/api/tokens
```

## 邮件配置

邮箱账号配置文件位于 `email_accounts.json`，填写账号信息并启用对应账号即可使用。

示例字段：
```json
{
  "key": "qq",
  "email": "you@qq.com",
  "username": "you@qq.com",
  "password": "app-password",
  "imapHost": "imap.qq.com",
  "imapPort": 993,
  "imapSsl": true,
  "smtpHost": "smtp.qq.com",
  "smtpPort": 465,
  "smtpSsl": true,
  "smtpStartTls": false,
  "enabled": true
}
```

## 配置参数

### 必需参数

| 参数 | 描述 |
|-----------|-------------|
| `-Dmodel` | 模型 ID (如 claude-sonnet-4-20250514, gpt-4, deepseek-chat) |
| `-Dapi_key` | API 认证密钥 |

### 可选参数

| 参数 | 默认值 | 描述 |
|-----------|---------|-------------|
| `-Dbase_url` | `https://api.anthropic.com` | API 基础地址 |
| `-Dproxy_host` | `127.0.0.1` | HTTP 代理主机 |
| `-Dproxy_port` | `10809` | HTTP 代理端口 |
| `-Dworkdir` | 当前目录 | 文件操作的工作目录 |
| `-Dallowed_ips` | `127.0.0.1,localhost,::1` | 允许访问的 IP 规则，支持逗号分隔和 `*` 通配符 |
| `-Dmax_tokens` | `4096` | 每次响应的最大令牌数 |
| `-Dtimeout` | `120` | 请求超时时间（秒） |
| `-Dsystem_prompt` | (自动生成) | 自定义系统提示词 |

## 支持的模型

### Anthropic 模型
- claude-sonnet-4-20250514
- claude-3-5-sonnet-20241022
- claude-3-opus-20240229

### OpenAI 兼容模型
- gpt-4
- gpt-4o
- gpt-3.5-turbo

### DeepSeek 模型
- deepseek-chat
- deepseek-coder

### 其他兼容模型
- 任何 OpenAI 兼容的 API 端点

## 环境变量

也可以使用环境变量：

```bash
export MODEL=claude-sonnet-4-20250514
export API_KEY=sk-xxx

java -jar agent.war
```

注意：环境变量只在系统属性未设置时生效。
