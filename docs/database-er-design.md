# 数据库 ER 设计

## 1. ER 关系图

```mermaid
erDiagram
    sys_user ||--o{ sys_user_role : has
    sys_role ||--o{ sys_user_role : has
    sys_role ||--o{ sys_role_permission : has
    sys_permission ||--o{ sys_role_permission : has

    llm_model ||--o{ agent_definition : uses
    agent_definition ||--o{ agent_tool_binding : binds
    agent_tool ||--o{ agent_tool_binding : bound_by
    agent_definition ||--o{ agent_knowledge_binding : binds
    knowledge_base ||--o{ agent_knowledge_binding : bound_by

    knowledge_base ||--o{ knowledge_document : contains
    knowledge_document ||--o{ knowledge_chunk : split_into

    agent_definition ||--o{ conversation : starts
    sys_user ||--o{ conversation : owns
    conversation ||--o{ conversation_message : contains
    conversation ||--o{ agent_trace_step : traces

    agent_definition ||--o{ token_usage_stat : consumes
    llm_model ||--o{ token_usage_stat : consumes

    sys_user ||--o{ audit_log : operates

    sys_user {
        bigint id PK
        varchar username UK
        varchar password_hash
        varchar email
        varchar status
        timestamp created_at
        timestamp updated_at
    }

    sys_role {
        bigint id PK
        varchar role_code UK
        varchar role_name
        varchar description
    }

    sys_permission {
        bigint id PK
        varchar perm_code UK
        varchar resource
        varchar action
        varchar description
    }

    llm_model {
        bigint id PK
        varchar model_code UK
        varchar provider
        varchar api_endpoint
        text api_key_encrypted
        jsonb default_params
        varchar status
    }

    agent_definition {
        bigint id PK
        varchar agent_code UK
        varchar name
        text system_prompt
        bigint model_id FK
        jsonb react_config
        jsonb rag_config
        varchar status
        int version
    }

    agent_tool {
        bigint id PK
        varchar tool_code UK
        varchar name
        varchar tool_type
        jsonb config_schema
        text description
    }

    knowledge_base {
        bigint id PK
        varchar kb_code UK
        varchar name
        varchar embedding_model
        jsonb split_config
        varchar status
    }

    knowledge_document {
        bigint id PK
        bigint kb_id FK
        varchar file_name
        varchar file_type
        varchar storage_path
        varchar vectorize_status
        int chunk_count
    }

    knowledge_chunk {
        bigint id PK
        bigint document_id FK
        bigint kb_id FK
        int chunk_index
        text content
        vector embedding
        tsvector content_tsv
    }

    conversation {
        bigint id PK
        varchar session_id UK
        bigint agent_id FK
        bigint user_id FK
        varchar title
        varchar status
        timestamp started_at
    }

    conversation_message {
        bigint id PK
        bigint conversation_id FK
        varchar role
        text content
        jsonb tool_calls
        int token_count
        int sequence_no
    }

    agent_trace_step {
        bigint id PK
        bigint conversation_id FK
        int step_no
        varchar step_type
        jsonb input_data
        jsonb output_data
        int duration_ms
    }

    token_usage_stat {
        bigint id PK
        date stat_date
        bigint agent_id FK
        bigint model_id FK
        bigint prompt_tokens
        bigint completion_tokens
        int request_count
        int success_count
        bigint avg_latency_ms
    }

    audit_log {
        bigint id PK
        bigint user_id FK
        varchar action
        varchar resource_type
        varchar resource_id
        text detail
        varchar ip_address
        timestamp created_at
    }

    workflow_definition {
        bigint id PK
        varchar workflow_code UK
        varchar name
        jsonb dag_definition
        varchar status
    }

    workflow_execution {
        bigint id PK
        bigint workflow_id FK
        varchar execution_id UK
        varchar status
        jsonb context
        timestamp started_at
        timestamp finished_at
    }
```

---

## 2. 表清单

| 分类 | 表名 | 说明 |
|------|------|------|
| 系统管理 | `sys_user` | 用户 |
| 系统管理 | `sys_role` | 角色 |
| 系统管理 | `sys_permission` | 权限 |
| 系统管理 | `sys_user_role` | 用户-角色关联 |
| 系统管理 | `sys_role_permission` | 角色-权限关联 |
| 系统管理 | `audit_log` | 操作审计日志 |
| 模型管理 | `llm_model` | LLM 模型配置 |
| Agent | `agent_definition` | Agent 定义 |
| Agent | `agent_tool` | 工具注册表 |
| Agent | `agent_tool_binding` | Agent-工具绑定 |
| 知识库 | `knowledge_base` | 知识库 |
| 知识库 | `agent_knowledge_binding` | Agent-知识库绑定 |
| 知识库 | `knowledge_document` | 文档 |
| 知识库 | `knowledge_chunk` | 文档切片（含向量） |
| 对话 | `conversation` | 会话 |
| 对话 | `conversation_message` | 消息 |
| 对话 | `agent_trace_step` | 推理链路追踪 |
| 统计 | `token_usage_stat` | Token 日统计 |
| 编排 | `workflow_definition` | 工作流定义 |
| 编排 | `workflow_execution` | 工作流执行记录 |

---

## 3. 索引设计要点

| 表 | 索引 | 用途 |
|----|------|------|
| `knowledge_chunk` | HNSW(embedding vector_cosine_ops) | 向量近似检索 |
| `knowledge_chunk` | GIN(content_tsv) | 全文关键词检索 |
| `knowledge_chunk` | (kb_id, document_id) | 按知识库过滤 |
| `conversation` | (user_id, started_at DESC) | 用户会话列表 |
| `conversation_message` | (conversation_id, sequence_no) | 消息顺序读取 |
| `agent_trace_step` | (conversation_id, step_no) | 链路追踪 |
| `token_usage_stat` | (stat_date, agent_id) | 仪表盘聚合 |
| `audit_log` | (created_at DESC) | 审计日志分页 |

---

## 4. 向量检索 SQL 示例（P4 实现参考）

```sql
-- 混合检索：向量 + 关键词 RRF 融合
WITH vector_search AS (
    SELECT id, content,
           1 - (embedding <=> :queryVector) AS vector_score,
           ROW_NUMBER() OVER (ORDER BY embedding <=> :queryVector) AS vector_rank
    FROM knowledge_chunk
    WHERE kb_id = :kbId
    ORDER BY embedding <=> :queryVector
    LIMIT 20
),
keyword_search AS (
    SELECT id, content,
           ts_rank(content_tsv, plainto_tsquery('simple', :keyword)) AS keyword_score,
           ROW_NUMBER() OVER (ORDER BY ts_rank(content_tsv, plainto_tsquery('simple', :keyword)) DESC) AS keyword_rank
    FROM knowledge_chunk
    WHERE kb_id = :kbId
      AND content_tsv @@ plainto_tsquery('simple', :keyword)
    LIMIT 20
)
SELECT COALESCE(v.id, k.id) AS id,
       COALESCE(v.content, k.content) AS content,
       COALESCE(1.0 / (60 + v.vector_rank), 0) + COALESCE(1.0 / (60 + k.keyword_rank), 0) AS rrf_score
FROM vector_search v
FULL OUTER JOIN keyword_search k ON v.id = k.id
ORDER BY rrf_score DESC
LIMIT :topK;
```

---

## 5. 初始化数据

- 超级管理员：`admin / Admin@123`（BCrypt 哈希，P2 实现）
- 默认角色：`SUPER_ADMIN`、`ADMIN`、`OPERATOR`、`VIEWER`
- 内置工具：`http_request`、`sql_query`、`calculator`、`web_search`
- 默认权限：覆盖 Agent、知识库、对话、模型、系统管理 CRUD

---

## 6. Flyway 迁移脚本

完整 DDL 见：`agent-admin/src/main/resources/db/migration/V1__init_schema.sql`

迁移命名规范：`V{version}__{description}.sql`

---

## 7. 数据安全

| 字段 | 策略 |
|------|------|
| `sys_user.password_hash` | BCrypt 加密 |
| `llm_model.api_key_encrypted` | AES-256-GCM 对称加密，密钥来自环境变量 |
| `audit_log` | 只追加，不物理删除 |
| 敏感字段 | API 响应脱敏（密钥显示 `sk-****`） |
