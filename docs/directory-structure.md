# 完整项目目录结构

> 第一阶段已创建骨架目录；标注 `[P2]`~`[P9]` 的目录/文件将在对应阶段实现。

```
agent-platform/
├── .github/
│   └── workflows/                          # [P9] GitHub Actions CI/CD
│       ├── ci.yml
│       └── cd.yml
├── docs/
│   ├── architecture.md                     # 架构设计
│   ├── database-er-design.md               # ER 设计
│   ├── tech-selection.md                   # 技术选型
│   └── directory-structure.md              # 本文件
├── deploy/                                 # [P9] 部署清单
│   ├── docker/
│   │   ├── Dockerfile
│   │   └── docker-compose.yml
│   ├── helm/
│   │   └── agent-platform/
│   │       ├── Chart.yaml
│   │       ├── values.yaml
│   │       └── templates/
│   └── grafana/
│       └── dashboards/
├── pom.xml
│
├── agent-common/                           # 通用模块
│   ├── pom.xml
│   └── src/
│       ├── main/java/com/enterprise/agent/common/
│       │   ├── constant/                   # [P2] 常量
│       │   ├── dto/                        # [P2] 通用 DTO
│       │   ├── enums/                      # [P2] 枚举
│       │   ├── exception/                  # [P2] 业务异常
│       │   ├── result/                     # [P2] Result<T> 统一返回
│       │   └── util/                       # [P2] 工具类
│       └── test/java/                      # [P8] 单元测试
│
├── agent-llm/                              # LLM 适配层
│   ├── pom.xml
│   └── src/main/java/com/enterprise/agent/llm/
│       ├── config/                         # [P3] 自动配置
│       ├── model/                          # [P3] 模型配置实体
│       ├── provider/                       # [P3] OpenAI/Azure/Qwen/DeepSeek/Ollama
│       ├── router/                         # [P3] 模型路由与热切换
│       ├── mock/                           # [P3] Mock LLM（离线测试）
│       └── service/                        # [P3] LlmService 门面
│
├── agent-core/                             # Agent 核心引擎
│   ├── pom.xml
│   └── src/main/java/com/enterprise/agent/core/
│       ├── agent/                          # [P3] Agent 定义与注册
│       ├── memory/                         # [P3] 短期/长期记忆
│       ├── react/                          # [P3] ReAct 推理循环
│       ├── tool/                           # [P3] Tool Calling
│       │   ├── builtin/                    # HTTP/SQL/Calculator/Search
│       │   └── registry/                   # 自定义工具注册
│       └── stream/                         # [P3] SSE/WebSocket 流式输出
│
├── agent-rag/                              # RAG 知识库
│   ├── pom.xml
│   └── src/main/java/com/enterprise/agent/rag/
│       ├── loader/                         # [P4] 文档加载 PDF/Word/MD/TXT/Web
│       ├── splitter/                       # [P4] 切分策略
│       ├── embedding/                      # [P4] 向量化
│       ├── retriever/                      # [P4] 混合检索 + 重排序
│       └── store/                          # [P4] pgvector 存储
│
├── agent-orchestrator/                     # 多 Agent 编排
│   ├── pom.xml
│   └── src/main/java/com/enterprise/agent/orchestrator/
│       ├── workflow/                       # [P5] 工作流定义
│       ├── engine/                         # [P5] 串行/并行/条件分支执行
│       ├── mq/                             # [P5] RabbitMQ 异步任务
│       └── scheduler/                      # [P5] 任务调度
│
├── agent-gateway/                          # API 网关层
│   ├── pom.xml
│   └── src/main/java/com/enterprise/agent/gateway/
│       ├── filter/                         # [P2/P6] 鉴权、限流过滤器
│       ├── ratelimit/                      # [P2] Redis 限流
│       └── circuitbreaker/                 # [P2] Resilience4j 熔断
│
├── agent-admin/                            # 管理后台服务端
│   ├── pom.xml
│   └── src/
│       ├── main/
│       │   ├── java/com/enterprise/agent/admin/
│       │   │   ├── config/                 # [P2] Security/Redis/MyBatis 配置
│       │   │   ├── controller/             # [P6] REST API
│       │   │   │   ├── AgentController
│       │   │   │   ├── KnowledgeBaseController
│       │   │   │   ├── ConversationController
│       │   │   │   ├── ModelController
│       │   │   │   ├── DashboardController
│       │   │   │   ├── UserController
│       │   │   │   └── AuditLogController
│       │   │   ├── service/                # [P6] 业务服务
│       │   │   ├── mapper/                 # [P6] MyBatis Mapper
│       │   │   ├── entity/                 # [P6] 数据库实体
│       │   │   ├── security/               # [P2] JWT + RBAC
│       │   │   └── metrics/                # [P6] 指标采集
│       │   └── resources/
│       │       ├── application.yml         # [P2]
│       │       ├── application-dev.yml
│       │       ├── application-prod.yml
│       │       ├── logback-spring.xml        # [P2] JSON 日志 + traceId
│       │       └── db/migration/             # Flyway 迁移脚本
│       │           └── V1__init_schema.sql
│       └── test/                           # [P8] 集成测试
│
├── agent-admin-ui/                         # 前端管理后台
│   ├── package.json                        # [P7]
│   ├── vite.config.ts
│   ├── tsconfig.json
│   └── src/
│       ├── api/                            # [P7] API 封装
│       ├── views/                          # [P7] 页面
│       │   ├── dashboard/                  # 仪表盘
│       │   ├── agent/                      # Agent 管理
│       │   ├── knowledge/                    # 知识库
│       │   ├── conversation/               # 对话监控
│       │   ├── model/                      # 模型管理
│       │   ├── system/                     # 用户/角色/权限
│       │   └── monitor/                    # 部署监控
│       ├── components/
│       ├── router/
│       ├── stores/
│       └── utils/
│
└── agent-bootstrap/                        # 主启动模块
    ├── pom.xml
    └── src/
        ├── main/
        │   ├── java/com/enterprise/agent/
        │   │   └── AgentPlatformApplication.java
        │   └── resources/
        │       └── application.yml
        └── test/
            └── java/                       # [P8] 启动冒烟测试
```

## 模块依赖关系

```
agent-bootstrap
    └── agent-admin
            ├── agent-gateway
            ├── agent-orchestrator
            │       └── agent-core
            │               └── agent-llm
            │                       └── agent-common
            ├── agent-rag
            │       └── agent-llm
            └── agent-core (transitive)
```

## 包命名规范

- 根包：`com.enterprise.agent`
- 各模块子包：`com.enterprise.agent.{module}`
- 遵循阿里巴巴 Java 开发规范：类名 UpperCamelCase，方法/变量 lowerCamelCase
