# 技术选型说明

## 1. 总览

| 技术领域 | 选型 | 版本 |
|----------|------|------|
| 语言 | Java | 21（虚拟线程） |
| 框架 | Spring Boot | 3.3.6 |
| AI 框架 | Spring AI | 1.0.0 |
| 构建 | Maven | 3.9+ 多模块 |
| ORM | **MyBatis-Plus** | 3.5.9 |
| 主数据库 | PostgreSQL | 16+ |
| 向量库 | pgvector | 0.7+ |
| 缓存 | Redis | 7+ |
| 消息队列 | RabbitMQ | 3.13+ |
| 安全 | Spring Security 6 + JWT | - |
| API 文档 | SpringDoc OpenAPI 3 | 2.6.0 |
| 弹性 | Resilience4j | 2.2.0 |
| 迁移 | Flyway | 10.21.0 |
| 可观测 | Micrometer + Prometheus + Grafana | - |
| 日志 | Logback + Loki | JSON 结构化 |
| 容器 | Docker + Compose + Helm | - |
| CI/CD | GitHub Actions | - |
| 前端 | Vue3 + TS + Element Plus + Vite | - |
| 测试 | JUnit 5 + Mockito + Testcontainers | - |

---

## 2. ORM 选型：MyBatis-Plus（推荐）vs Spring Data JPA

### 最终决策：**MyBatis-Plus**

### 对比分析

| 维度 | MyBatis-Plus | Spring Data JPA |
|------|-------------|-----------------|
| SQL 控制力 | ✅ 原生 SQL / 复杂查询灵活 | ⚠️ JPQL/Criteria 复杂查询冗长 |
| pgvector 支持 | ✅ 直接编写向量 SQL | ⚠️ 需 Native Query 绕过 ORM |
| 报表/聚合查询 | ✅ 仪表盘多维度统计友好 | ⚠️ 性能调优困难 |
| 开发效率 | ✅ CRUD 代码生成、分页插件 | ✅ Repository 约定优于配置 |
| 团队生态 | ✅ 国内主流，阿里规范文档丰富 | ✅ Spring 原生，国际主流 |
| 学习曲线 | 低（SQL 直观） | 中（需理解 JPA 生命周期） |
| 缓存一致性 | 手动控制，可预测 | 一级/二级缓存易出坑 |

### 选择理由

1. **RAG 向量检索**：pgvector 的 `<=>` 余弦距离、混合检索（向量 + 全文检索 `tsvector`）需要精细 SQL 控制，MyBatis 更直接。
2. **管理后台统计**：Token 消耗趋势、调用成功率、响应时长分布等需要复杂聚合 SQL，MyBatis-Plus 的 `@Select` 或 XML 映射更合适。
3. **性能可预测**：LLM 平台 I/O 密集，数据库查询需精确索引与执行计划优化，MyBatis 对 SQL 有完全掌控。
4. **国内工程实践**：与阿里巴巴 Java 开发规范、现有 DBA 审 SQL 流程契合。

### 补充策略

- 简单 CRUD 使用 MyBatis-Plus `BaseMapper` + `LambdaQueryWrapper`
- 复杂查询使用 XML Mapper
- 向量操作使用 `@Select` 原生 SQL + `PgVectorTypeHandler`（P4 实现）

---

## 3. JDK 21 虚拟线程

**选型理由：**

- Agent 推理链路中，单次请求涉及多次 LLM HTTP 调用、RAG 检索、Tool 执行，均为阻塞 I/O
- 虚拟线程使每个请求可用独立线程，无需维护巨大平台线程池
- Spring Boot 3.3 原生支持：`spring.threads.virtual.enabled=true`

**注意事项：**

- 不使用 `synchronized` 包裹 I/O 操作（避免 pin 虚拟线程）
- Redis/Lettuce、JDBC 驱动需确认虚拟线程兼容（PostgreSQL JDBC 42.7+ 已支持）

---

## 4. Spring AI 1.0.x

**选型理由：**

- Spring 官方 AI 抽象层，与 Spring Boot 生态深度集成
- 内置 OpenAI、Ollama、Azure 等 Provider
- 提供 `ChatClient`、`EmbeddingModel`、`VectorStore` 统一 API
- 支持 Function Calling / Tool 注解

**扩展策略：**

- 通义千问、DeepSeek 通过 OpenAI 兼容 API 或自定义 `ChatModel` 实现
- 封装 `LlmRouter` 实现运行时模型热切换
- 提供 `MockChatModel` 用于离线测试

---

## 5. PostgreSQL + pgvector

**选型理由：**

- 单一数据库同时承载业务数据与向量存储，降低运维复杂度
- pgvector 支持 IVFFlat / HNSW 索引，百万级向量性能可接受
- PostgreSQL 全文检索（`tsvector`）可与向量检索组合实现混合召回
- 事务一致性：文档元数据与向量片段同一事务提交

**对比 Milvus / Qdrant：**

- 独立向量库性能更优，但增加运维成本与数据同步复杂度
- 企业初期数据量可控，pgvector 性价比更高
- 后期可通过只读副本或迁移至专用向量库扩展

---

## 6. Redis

**用途：**

| 场景 | 数据结构 |
|------|----------|
| JWT Refresh Token | String + TTL |
| 会话短期记忆 | Hash / List |
| API 限流 | String（滑动窗口）/ Lua |
| Agent 配置热更新 | Pub/Sub |
| 幂等性 Token | String + TTL |

---

## 7. RabbitMQ

**选型理由：**

- 工作流编排中，子 Agent 任务异步执行、结果回调
- 支持延迟队列（TTL + DLX）实现超时控制
- 管理界面友好，Spring AMQP 集成成熟

**对比 Kafka：**

- Kafka 适合大数据流，本场景消息量适中、需复杂路由，RabbitMQ 更合适

---

## 8. Spring Security 6 + JWT

- 无状态 REST API，不使用 Session
- RBAC 权限模型：`sys_user` → `sys_role` → `sys_permission`
- 方法级安全：`@PreAuthorize`
- CORS 配置供 `agent-admin-ui` 跨域访问

---

## 9. 可观测性栈

```
应用 → Actuator (/actuator/prometheus)
     → Micrometer Registry
     → Prometheus (抓取)
     → Grafana (可视化)

应用 → Logback (JSON Layout)
     → stdout / file
     → Promtail
     → Loki
     → Grafana (日志查询)
```

**关键自定义指标：**

- `agent.llm.tokens.total`（Counter，按 model/agent 标签）
- `agent.llm.request.duration`（Timer）
- `agent.tool.calls.total`（Counter）
- `agent.rag.retrieval.duration`（Timer）

---

## 10. 前端：Vue3 + Element Plus

**选型理由：**

- Element Plus 提供完善的后台管理组件（表格、表单、图表容器）
- Vue3 Composition API + TypeScript 类型安全
- Vite 快速 HMR，独立部署或嵌入 Spring Boot 静态资源

---

## 11. 测试策略

| 层级 | 工具 | 说明 |
|------|------|------|
| 单元测试 | JUnit 5 + Mockito | 核心引擎、Tool、Router |
| 集成测试 | Testcontainers | 真实 PG/Redis/RabbitMQ |
| API 测试 | MockMvc / WebTestClient | 关键 REST 接口 |
| LLM Mock | 自定义 MockChatModel | 无 API Key 离线运行 |
| 覆盖率 | JaCoCo | 核心模块 ≥ 70% |

---

## 12. 部署方案

| 环境 | 方案 |
|------|------|
| 开发 | Docker Compose 一键启动全部依赖 |
| 测试 | GitHub Actions + Testcontainers |
| 生产 | Kubernetes + Helm Chart + HPA |
| 镜像 | 多阶段 Dockerfile（eclipse-temurin:21-jre-alpine） |

---

## 13. 版本锁定策略

- 父 POM `dependencyManagement` 统一版本
- Spring Boot BOM + Spring AI BOM 导入
- 每月评估依赖安全公告（Dependabot，P9 配置）
