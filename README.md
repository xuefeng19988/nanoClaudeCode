# nanoClaudeCode

一个基于 Tomcat 的 Java Web AI Coding Agent（WAR），提供网页端交互与工具调用能力。

## 目录说明

- `src/`：核心源码与 Web 资源
- `docs/`：使用与开发文档
- `deploy.ps1`：Windows 下构建/部署脚本（可选）

说明：`conf/`、`logs/`、`chat/`、`model-configs/`、`uploads/`、`target/`、`releases/` 以及本地 JDK/Maven/Tomcat 目录属于运行/环境产物，不纳入版本控制。

## 构建

需要：JDK 17、Maven 3.9+

```bash
mvn -DskipTests clean package
```

输出：`target/agent.war`

## 运行（Tomcat）

1. 安装/准备 Tomcat 9
2. 将 `target/agent.war` 复制到 `TOMCAT_HOME/webapps/`
3. 启动 Tomcat 后访问应用（默认端口取决于 Tomcat 配置）

## 配置

运行目录下创建 `conf/config.properties`（自行维护，不提交），常用项：

```properties
model=deepseek-chat
base_url=https://api.deepseek.com
api_key=YOUR_KEY_HERE
timeout=600
max_tokens=4096
```

## 文档

详见 `docs/` 目录。
