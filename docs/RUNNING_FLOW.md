# Nano Claude Code - 项目运行流程图 (Running Flowchart)

本文档展示了 Nano Claude Code 系统的启动流程、请求处理逻辑以及关键模块的交互时序。

## 1. 系统启动流程 (Startup Sequence)

```mermaid
graph TD
    Start[运行 start.ps1] --> CheckEnv{环境检查}
    CheckEnv -- JDK/Tomcat缺失 --> AutoDeploy[自动部署/复制]
    CheckEnv -- 存在 --> LoadConfig[加载 config.ps1]
    
    LoadConfig --> SetPorts[设置端口 (HTTP/Shutdown/AJP)]
    SetPorts --> SetWorkDir[设置工作目录 (WorkDir)]
    SetWorkDir --> StartTomcat[启动 Tomcat (catalina.bat run)]
    
    StartTomcat --> ServletInit[AgentServlet 初始化]
    ServletInit --> LoadProps[加载 config.properties]
    ServletInit --> InitModules[初始化模块]
    
    InitModules --> InitSkills[加载 SkillManager (skills.json)]
    InitModules --> InitEmail[加载 EmailAccountStore (email_accounts.json)]
    InitModules --> InitHistory[加载 HistoryManager (chat/sessions)]
    
    InitSkills --> Ready((系统就绪))
    InitEmail --> Ready
    InitHistory --> Ready
```

## 2. 用户请求处理流程 (Request Handling Flow)

```mermaid
sequenceDiagram
    participant User as 用户 (Browser)
    participant UI as 前端 (app.js)
    participant Servlet as 后端 (AgentServlet)
    participant LLM as 模型服务 (DeepSeek/Claude)
    participant Tools as 工具/技能 (Tools/Skills)

    User->>UI: 输入问题/指令
    UI->>Servlet: POST /api/chat (message, history)
    Servlet->>Servlet: 校验 Session & IP 白名单
    
    loop 思考与执行循环 (Thinking Loop)
        Servlet->>LLM: 发送 Prompt (包含工具定义)
        LLM-->>Servlet: 返回流式响应 (Thinking/Content/ToolCall)
        
        alt 包含工具调用 (Tool Call)
            Servlet->>UI: 推送工具调用状态 (Thinking...)
            Servlet->>Tools: 执行工具 (如: ReadFile, RunCommand, Skill)
            Tools-->>Servlet: 返回执行结果 (Output/Error)
            Servlet->>LLM: 提交工具结果 (ToolOutput)
        else 普通回复 (Content)
            Servlet->>UI: 推送文本内容 (SSE Stream)
        end
    end

    Servlet-->>UI: 完成响应 (Done)
    UI-->>User: 显示最终回复
```

## 3. 技能执行逻辑 (Skill Execution Logic)

```mermaid
graph LR
    UserRequest[用户意图] --> AgentAnalysis[Agent 意图识别]
    AgentAnalysis -- 匹配技能 --> InvokeSkill[调用 Skill 工具]
    
    InvokeSkill --> LoadSkillDef[读取 skills.json 定义]
    LoadSkillDef --> RenderTemplate[渲染 Prompt 模板]
    RenderTemplate --> LLMRequest[请求 LLM 生成执行计划]
    
    LLMRequest --> ExecutePlan[执行具体操作 (API/Command/File)]
    ExecutePlan --> ReturnResult[返回执行结果]
    ReturnResult --> UserResponse[反馈给用户]
```

## 4. 目录结构与数据流向

```mermaid
graph TD
    subgraph "WorkDir (工作目录)"
        Config[conf/config.properties]
        Skills[conf/skills.json]
        Memory[conf/Memory.md]
        Email[conf/email_accounts.json]
        ChatLogs[chat/sessions/*.json]
        GenFiles[* (生成文件)]
    end

    subgraph "Runtime (运行时)"
        AgentServlet
        Tomcat
    end

    AgentServlet -- 读取/保存 --> Config
    AgentServlet -- 加载 --> Skills
    AgentServlet -- 读写 --> Email
    AgentServlet -- 记录会话 --> ChatLogs
    AgentServlet -- 生成代码/文件 --> GenFiles
```
