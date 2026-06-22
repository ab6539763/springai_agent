# 核心架构设计

## 1. 架构愿景

构建一套**可扩展、可观测、可运维**的企业级 AI Agent 平台，支持：

- 声明式 Agent 配置与动态热更新
- 多模型 LLM 适配与运行时切换
- RAG 增强检索与混合召回
- 多 Agent 工作流编排（串行 / 并行 / 条件分支）
- 完整 RBAC 管理后台与全链路对话追踪
- 云原生部署（Docker Compose 开发 / Kubernetes 生产）

---

## 2. 逻辑架构图

```mermaid
flowchart TB
    subgraph Client["客户端层"]
        UI["agent-admin-ui<br/>Vue3 + Element Plus"]
        API_Client["外部 API 调用方"]
    end

    subgraph Gateway["接入层 agent-gateway"]
        Auth["JWT 鉴权"]
        RateLimit["Redis 限流"]
        Breaker["Resilience4j 熔断"]
    end

    subgraph Admin["管理服务 agent-admin"]
        REST["REST API"]
        Security["Spring Security + RBAC"]
        Dashboard["仪表盘 / 监控统计"]
        CRUD["Agent / 知识库 / 用户 CRUD"]
    end

    subgraph Engine["Agent 引擎层"]
        Core["agent-core<br/>ReAct + Tool Calling + Memory"]
        LLM["agent-llm<br/>多模型适配层"]
        RAG["agent-rag<br/>文档解析 + 向量检索"]
        Orch["agent-orchestrator<br/>工作流编排"]
    end

    subgraph Infra["基础设施层"]
        PG[("PostgreSQL<br/>业务数据")]
        Vector[("pgvector<br/>向量存储")]
        Redis[("Redis<br/>缓存/会话/限流")]
        MQ["RabbitMQ<br/>异步任务"]
        Prom["Prometheus + Grafana"]
        Loki["Loki<br/>结构化日志"]
    end

    subgraph External["外部服务"]
        OpenAI["OpenAI / Azure"]
        Qwen["通义千问"]
        DeepSeek["DeepSeek"]
        Ollama["Ollama 本地"]
    end

    UI --> Gateway
    API_Client --> Gateway
    Gateway --> Admin
    Admin --> Core
    Admin --> Orch
    Core --> LLM
    Core --> RAG
    Orch --> Core
    Orch --> MQ
    LLM --> OpenAI
    LLM --> Qwen
    LLM --> DeepSeek
    LLM --> Ollama
    RAG --> Vector
    Admin --> PG
    Core --> Redis
    Admin --> Redis
    Admin --> Prom
    Admin --> Loki
```

---

## 3. 部署架构图（生产环境）

```mermaid
flowchart LR
    subgraph K8s["Kubernetes Cluster"]
        Ingress["Ingress / Nginx"]
        subgraph AppPod["agent-platform Pod"]
            Boot["agent-bootstrap"]
        end
        HPA["HPA 自动扩缩容"]
        CM["ConfigMap"]
        Secret["Secret"]
    end

    subgraph Data["有状态服务"]
        PG_Cluster[("PostgreSQL<br/>+ pgvector")]
        Redis_Cluster[("Redis Cluster")]
        MQ_Cluster["RabbitMQ Cluster"]
    end

    subgraph Observability["可观测性"]
        Prom_Server["Prometheus"]
        Grafana["Grafana"]
        Loki_Server["Loki"]
    end

    Ingress --> Boot
    HPA --> AppPod
    CM --> Boot
    Secret --> Boot
    Boot --> PG_Cluster
    Boot --> Redis_Cluster
    Boot --> MQ_Cluster
    Boot --> Prom_Server
    Boot --> Loki_Server
    Prom_Server --> Grafana
    Loki_Server --> Grafana
```

---

## 4. Agent 推理时序图（ReAct + Tool Calling）

```mermaid
sequenceDiagram
    participant User as 用户/客户端
    participant Admin as agent-admin
    participant Core as agent-core
    participant LLM as agent-llm
    participant Tool as Tool Registry
    participant RAG as agent-rag
    participant Redis as Redis
    participant PG as PostgreSQL

    User->>Admin: POST /api/v1/chat (SSE)
    Admin->>Core: 执行 Agent（agentId, sessionId, message）
    Core->>Redis: 加载短期记忆（会话上下文）
    Core->>RAG: 混合检索相关知识片段
    RAG-->>Core: Top-K 文档块
    loop ReAct 循环（maxRounds 限制）
        Core->>LLM: 推理请求（system + tools + context）
        LLM-->>Core: 响应（文本 或 tool_calls）
        alt 需要调用工具
            Core->>Tool: 执行工具（HTTP/SQL/Search...）
            Tool-->>Core: 工具结果
            Core->>PG: 记录推理链路步骤
        else 最终回答
            Core->>Redis: 更新短期记忆
            Core->>PG: 持久化对话与 Token 统计
        end
    end
    Core-->>Admin: 流式输出（SSE）
    Admin-->>User: text/event-stream
```

---

## 5. 模块职责边界

| 模块 | 职责 | 禁止越界 |
|------|------|----------|
| `agent-common` | 通用 DTO、异常、常量、工具 | 不依赖业务模块 |
| `agent-llm` | 模型抽象、提供商适配、路由 | 不包含 Agent 业务逻辑 |
| `agent-core` | ReAct 循环、Tool、Memory | 不直接暴露 REST API |
| `agent-rag` | 文档解析、Embedding、检索 | 不处理用户权限 |
| `agent-orchestrator` | 工作流 DSL 解析与执行 | 不实现具体 Tool |
| `agent-gateway` | 横切关注点（鉴权/限流） | 不含业务 CRUD |
| `agent-admin` | REST API、RBAC、监控聚合 | 编排逻辑委托 orchestrator |
| `agent-bootstrap` | 启动装配、Profile 激活 | 不含业务代码 |
| `agent-admin-ui` | 可视化管理界面 | 独立前端工程 |

---

## 6. 关键设计决策

### 6.1 单体模块化 vs 微服务

**决策：模块化单体（Modular Monolith）+ 可选拆分**

- 当前阶段所有 Java 模块打包为单一可执行 JAR（`agent-bootstrap`）
- 模块间通过 Maven 依赖边界隔离，未来可按模块拆分为独立微服务
- `agent-gateway` 逻辑先以内嵌 Filter 实现，后期可独立为 Spring Cloud Gateway

### 6.2 虚拟线程（JDK 21）

```yaml
spring:
  threads:
    virtual:
      enabled: true
```

- LLM 调用、RAG 检索、HTTP Tool 均为 I/O 密集型，虚拟线程可显著提升并发能力
- 避免传统线程池在大量阻塞等待时的线程耗尽问题

### 6.3 配置驱动 Agent

Agent 定义支持 **YAML 文件** 与 **数据库动态配置** 双模式：

```yaml
# 示例：resources/agents/customer-service.yaml
id: customer-service
name: 客服助手
modelRef: gpt-4o
systemPrompt: |
  你是一名专业客服...
tools:
  - http_request
  - knowledge_search
rag:
  knowledgeBaseId: kb-001
  topK: 5
react:
  maxRounds: 10
  timeoutSeconds: 120
```

后台修改后通过 Redis Pub/Sub 通知引擎热加载。

### 6.4 流式输出

- **SSE**（默认）：适用于 HTTP 单向流，管理后台对话框
- **WebSocket**：适用于双向实时通信场景
- 统一 `StreamEvent` 协议：`thinking` / `tool_call` / `tool_result` / `token` / `done` / `error`

### 6.5 安全模型

```
用户 ──N:N── 角色 ──N:N── 权限（资源:操作）
```

- JWT Access Token（15min）+ Refresh Token（7d，Redis 存储）
- 接口级 `@PreAuthorize("hasAuthority('agent:create')")`
- 敏感操作（模型密钥、用户删除）记录审计日志

### 6.6 可观测性

| 信号 | 方案 |
|------|------|
| 指标 | Micrometer → Prometheus → Grafana |
| 日志 | Logback JSON → Loki（含 traceId） |
| 健康 | Spring Boot Actuator `/actuator/health` |
| 链路 | MDC traceId + 推理步骤表 `agent_trace_step` |

---

## 7. API 设计规范

- 基础路径：`/api/v1`
- 统一返回：`Result<T> { code, message, data, traceId, timestamp }`
- 分页：`PageResult<T> { records, total, page, size }`
- 错误码：4 位业务码 + HTTP 状态码映射
- 文档：SpringDoc OpenAPI 3 → `/swagger-ui.html`

---

## 8. 数据流概览

```
文档上传 → 解析切分 → Embedding → pgvector 存储
                                    ↓
用户提问 → Agent 引擎 → RAG 检索 ←──┘
              ↓
         LLM 推理 ←→ Tool 调用
              ↓
         流式响应 → 对话持久化 → 仪表盘统计
```

---

## 9. 非功能性需求

| 维度 | 目标 |
|------|------|
| 可用性 | 核心服务 99.9%，支持 HPA 水平扩展 |
| 性能 | P99 首 Token 延迟 < 2s（取决于模型） |
| 安全 | OWASP Top 10 防护，密钥加密存储 |
| 测试 | 核心模块单测覆盖率 ≥ 70% |
| 部署 | 一键 docker-compose 开发环境 |

---

## 10. 后续阶段衔接

| 阶段 | 架构落点 |
|------|----------|
| P2 | `agent-common` 基础设施 + Security 骨架 |
| P3 | `agent-core` + `agent-llm` 推理主链路 |
| P4 | `agent-rag` pgvector 混合检索 |
| P5 | `agent-orchestrator` RabbitMQ 编排 |
| P6 | `agent-admin` 全量 REST + Flyway |
| P7 | `agent-admin-ui` 可视化 |
| P8 | Testcontainers 集成测试 |
| P9 | Helm + GitHub Actions |
