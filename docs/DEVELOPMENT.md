# 开发手册

## 开发环境

### 环境要求
- JDK 1.7 或更高版本
- Maven 3.0 或更高版本

### 构建命令

```bash
# 构建 WAR 包
mvn clean package -DskipTests

# 运行测试
mvn test

# 运行嵌入式 Jetty
mvn jetty:run

# 仅编译
mvn compile
```

## 代码结构

### 包: `webber.vsb.agent`

| 类 | 描述 |
|-------|-------------|
| `Main.java` | 命令行入口点 |
| `Agent.java` | 核心代理循环实现 |

### 包: `webber.vsb.agent.config`

| 类 | 描述 |
|-------|-------------|
| `Config.java` | 通过系统属性进行配置管理 |
| `ModelConfigManager.java` | 模型配置管理器 |

### 包: `webber.vsb.agent.client`

| 类 | 描述 |
|-------|-------------|
| `LLMClient.java` | LLM 客户端接口 |
| `AnthropicClient.java` | Anthropic API 实现 |
| `OpenAIClient.java` | OpenAI 兼容 API 实现 |

### 包: `webber.vsb.agent.tools`

| 类 | 描述 |
|-------|-------------|
| `Tool.java` | 工具接口 |
| `ToolRegistry.java` | 工具注册和调度 |
| `BashTool.java` | Shell 命令执行 |
| `ReadFileTool.java` | 文件读取 |
| `WriteFileTool.java` | 文件写入 |
| `EditFileTool.java` | 文件编辑 |

### 包: `webber.vsb.agent.message`

| 类 | 描述 |
|-------|-------------|
| `Message.java` | 聊天消息表示 |
| `ToolUse.java` | 工具调用请求 |
| `ToolResult.java` | 工具执行结果 |

### 包: `webber.vsb.agent.web`

| 类 | 描述 |
|-------|-------------|
| `AgentServlet.java` | REST API 服务端 |
| `WebInitializer.java` | Web 应用初始化器 |

### 包: `webber.vsb.agent.util`

| 类 | 描述 |
|-------|-------------|
| `Logger.java` | 日志记录到 error.log |
| `TokenTracker.java` | Token 使用跟踪到 Token.md |
| `ProjectMemory.java` | 加载 CLAUDE.md 作为项目记忆 |

## 添加自定义工具

1. 实现 `Tool` 接口:

```java
package webber.vsb.agent.tools;

import java.util.HashMap;
import java.util.Map;

public class MyCustomTool implements Tool {
    
    @Override
    public String getName() {
        return "my_tool";
    }
    
    @Override
    public String getDescription() {
        return "我的工具描述";
    }
    
    @Override
    public Map<String, Object> getInputSchema() {
        Map<String, Object> schema = new HashMap<String, Object>();
        schema.put("type", "object");
        
        Map<String, Object> properties = new HashMap<String, Object>();
        properties.put("param1", createStringSchema("参数描述"));
        schema.put("properties", properties);
        
        List<String> required = new ArrayList<String>();
        required.add("param1");
        schema.put("required", required);
        
        return schema;
    }
    
    private Map<String, Object> createStringSchema(String description) {
        Map<String, Object> schema = new HashMap<String, Object>();
        schema.put("type", "string");
        schema.put("description", description);
        return schema;
    }
    
    @Override
    public String execute(Map<String, Object> input) {
        // 你的实现
        return "结果";
    }
}
```

2. 注册工具:

```java
Agent agent = new Agent();
agent.getToolRegistry().register(new MyCustomTool());
```

## 安全注意事项

- 所有文件操作限制在工作目录内
- 危险 Shell 命令被阻止
- API 密钥不应提交到版本控制

## Web 界面功能

### 中文界面
- 点击右上角 "EN" 按钮切换到英文
- 点击 "中文" 切换回中文

### 模型配置
- 点击 "模型配置" 标签
- 使用预设快速选择模型（Claude、DeepSeek、OpenAI、GLM）
- 填写配置名称、Model ID、API Key
- 点击 "保存配置"
- 点击 "使用" 切换到该模型
- 点击 "删除" 删除不需要的配置

### 日志查看
- 点击 "日志" 标签查看应用程序日志

### Token 使用统计
- 点击 "Token使用" 标签查看 Token 使用情况
