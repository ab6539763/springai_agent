# 企业级 AI Agent 平台

基于 **Spring Boot 3.3.x + Spring AI 1.0.x + JDK 21** 构建的多模块 Monorepo，提供 Agent 引擎、RAG 知识库、多 Agent 编排、可视化管理后台及完整 DevOps 能力。

## 项目结构

```
agent-platform/
├── pom.xml                          # 父 POM（依赖版本统一管理）
├── docs/                            # 架构与设计文档
│   ├── architecture.md              # 核心架构设计
│   ├── database-er-design.md        # 数据库 ER 设计
│   ├── tech-selection.md            # 技术选型说明
│   └── directory-structure.md       # 完整目录结构
├── agent-common/                    # 通用模块
├── agent-llm/                       # LLM 适配层
├── agent-core/                      # Agent 核心引擎
├── agent-rag/                       # RAG 知识库
├── agent-orchestrator/              # 多 Agent 编排
├── agent-gateway/                   # API 网关层
├── agent-admin/                     # 管理后台服务端
├── agent-admin-ui/                  # Vue3 管理前端（独立模块）
└── agent-bootstrap/                 # 主启动模块
```

## 技术栈

| 类别 | 技术 |
|------|------|
| 运行时 | JDK 21（虚拟线程） |
| 框架 | Spring Boot 3.3.6、Spring AI 1.0.0 |
| 数据库 | PostgreSQL + pgvector |
| 缓存 | Redis |
| 消息 | RabbitMQ |
| ORM | MyBatis-Plus |
| 安全 | Spring Security 6 + JWT + RBAC |
| 可观测 | Actuator + Micrometer + Prometheus |
| 前端 | Vue3 + TypeScript + Element Plus + Vite |

## 快速开始（第一阶段）

### 环境要求

- JDK 21+
- Maven 3.9+
- （后续阶段）Docker、PostgreSQL、Redis、RabbitMQ

### 编译

```bash
mvn clean compile -DskipTests
```

### 打包

```bash
mvn clean package -DskipTests
```

### 配置管理（Nacos）

业务配置统一使用 **Nacos 配置中心**（非 K8s ConfigMap）：

| Nacos DataId | 说明 |
|--------------|------|
| `agent-platform.yaml` | 平台通用配置 |
| `agent-llm.yaml` | LLM 模型配置（支持热切换） |
| `agent-rag.yaml` | RAG 知识库配置 |
| `agent-orchestrator.yaml` | 工作流编排与 RabbitMQ 配置 |
| `agent-agents.yaml` | Agent 声明式定义 |

示例配置见 `deploy/nacos/`，导入后支持动态刷新。

```bash
# 启动依赖（含 Nacos）
docker compose up -d
# Nacos 控制台: http://localhost:8848/nacos  (nacos/nacos)
```

### Agent 对话接口

```bash
# 登录后调用（需 agent:debug 权限）
curl -X POST http://localhost:8080/api/v1/agents/chat \
  -H "Authorization: Bearer <token>" \
  -H 'Content-Type: application/json' \
  -d '{"agentCode":"default-assistant","message":"请计算 12+8"}'
```

### 运行（需 PostgreSQL + Redis）

```bash
# 启动依赖（或本地安装 PostgreSQL/pgvector + Redis）
docker compose up -d

# 启动应用
mvn clean install -DskipTests
mvn -pl agent-bootstrap spring-boot:run -Dspring-boot.run.profiles=dev
```

默认管理员：`admin` / `Admin@123`

### 关键接口

| 接口 | 说明 |
|------|------|
| `GET /actuator/health` | 健康检查 |
| `POST /api/v1/auth/login` | 登录获取 JWT |
| `POST /api/v1/auth/refresh` | 刷新令牌 |
| `GET /api/v1/auth/me` | 当前用户信息 |
| `GET /swagger-ui.html` | API 文档 |
| `POST /api/v1/knowledge-bases` | 创建知识库 |
| `POST /api/v1/knowledge-bases/{id}/documents` | 上传文档并向量化 |
| `POST /api/v1/knowledge-bases/{id}/retrieve` | 检索测试 |
| `POST /api/v1/workflows` | 创建工作流 |
| `POST /api/v1/workflows/{id}/execute` | 执行工作流 |
| `GET /api/v1/workflows/executions/{executionId}` | 查询执行状态 |

### 测试

```bash
mvn clean package   # 单元测试（集成测试需 Docker 环境）
```

## 分阶段交付计划

| 阶段 | 内容 | 状态 |
|------|------|------|
| 1 | 项目骨架、POM、架构设计、ER 设计 | ✅ |
| 2 | common、统一返回、异常、安全鉴权 | ✅ |
| 3 | LLM 适配层 + Agent 核心 + Tool Calling | ✅ |
| 4 | RAG 知识库 + 向量检索 | ✅ |
| 5 | Agent 编排引擎 | ✅ 当前 |
| 6 | Admin 后端 REST 接口 | 待确认 |
| 7 | 前端可视化管理后台 | 待确认 |
| 8 | 单元测试与集成测试 | 待确认 |
| 9 | Docker / K8s / CI-CD | 待确认 |

## 文档索引

- [架构设计](docs/architecture.md)
- [数据库 ER 设计](docs/database-er-design.md)
- [技术选型说明](docs/tech-selection.md)
- [完整目录结构](docs/directory-structure.md)

## License

Proprietary - Enterprise Internal Use
