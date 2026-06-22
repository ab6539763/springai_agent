-- ============================================================
-- V1: 企业级 AI Agent 平台 - 初始化数据库 Schema
-- 数据库: PostgreSQL 16+ / pgvector 0.7+
-- ============================================================

CREATE EXTENSION IF NOT EXISTS vector;
CREATE EXTENSION IF NOT EXISTS pg_trgm;

-- ------------------------------------------------------------
-- 系统管理：用户 / 角色 / 权限 (RBAC)
-- ------------------------------------------------------------

CREATE TABLE sys_user (
    id              BIGSERIAL PRIMARY KEY,
    username        VARCHAR(64)  NOT NULL,
    password_hash   VARCHAR(128) NOT NULL,
    email           VARCHAR(128),
    phone           VARCHAR(32),
    nickname        VARCHAR(64),
    avatar_url      VARCHAR(512),
    status          VARCHAR(16)  NOT NULL DEFAULT 'ACTIVE',
    last_login_at   TIMESTAMP,
    created_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted         SMALLINT     NOT NULL DEFAULT 0,
    CONSTRAINT uk_sys_user_username UNIQUE (username)
);

CREATE INDEX idx_sys_user_status ON sys_user (status) WHERE deleted = 0;

CREATE TABLE sys_role (
    id              BIGSERIAL PRIMARY KEY,
    role_code       VARCHAR(64)  NOT NULL,
    role_name       VARCHAR(64)  NOT NULL,
    description     VARCHAR(256),
    status          VARCHAR(16)  NOT NULL DEFAULT 'ACTIVE',
    created_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted         SMALLINT     NOT NULL DEFAULT 0,
    CONSTRAINT uk_sys_role_code UNIQUE (role_code)
);

CREATE TABLE sys_permission (
    id              BIGSERIAL PRIMARY KEY,
    perm_code       VARCHAR(128) NOT NULL,
    resource        VARCHAR(64)  NOT NULL,
    action          VARCHAR(32)  NOT NULL,
    description     VARCHAR(256),
    created_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_sys_permission_code UNIQUE (perm_code)
);

CREATE TABLE sys_user_role (
    id              BIGSERIAL PRIMARY KEY,
    user_id         BIGINT NOT NULL,
    role_id         BIGINT NOT NULL,
    created_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_user_role UNIQUE (user_id, role_id),
    CONSTRAINT fk_user_role_user FOREIGN KEY (user_id) REFERENCES sys_user (id),
    CONSTRAINT fk_user_role_role FOREIGN KEY (role_id) REFERENCES sys_role (id)
);

CREATE TABLE sys_role_permission (
    id              BIGSERIAL PRIMARY KEY,
    role_id         BIGINT NOT NULL,
    permission_id   BIGINT NOT NULL,
    created_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_role_permission UNIQUE (role_id, permission_id),
    CONSTRAINT fk_role_perm_role FOREIGN KEY (role_id) REFERENCES sys_role (id),
    CONSTRAINT fk_role_perm_perm FOREIGN KEY (permission_id) REFERENCES sys_permission (id)
);

CREATE TABLE audit_log (
    id              BIGSERIAL PRIMARY KEY,
    user_id         BIGINT,
    username        VARCHAR(64),
    action          VARCHAR(64)  NOT NULL,
    resource_type   VARCHAR(64),
    resource_id     VARCHAR(64),
    detail          TEXT,
    ip_address      VARCHAR(64),
    user_agent      VARCHAR(512),
    trace_id        VARCHAR(64),
    created_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_audit_log_created_at ON audit_log (created_at DESC);
CREATE INDEX idx_audit_log_user_id ON audit_log (user_id);

-- ------------------------------------------------------------
-- LLM 模型管理
-- ------------------------------------------------------------

CREATE TABLE llm_model (
    id                  BIGSERIAL PRIMARY KEY,
    model_code          VARCHAR(64)  NOT NULL,
    model_name          VARCHAR(128) NOT NULL,
    provider            VARCHAR(32)  NOT NULL,
    api_endpoint        VARCHAR(512),
    api_key_encrypted   TEXT,
    default_params      JSONB        NOT NULL DEFAULT '{}',
    max_tokens          INTEGER      DEFAULT 4096,
    status              VARCHAR(16)  NOT NULL DEFAULT 'ACTIVE',
    last_test_at        TIMESTAMP,
    last_test_status    VARCHAR(16),
    created_at          TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at          TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted             SMALLINT     NOT NULL DEFAULT 0,
    CONSTRAINT uk_llm_model_code UNIQUE (model_code)
);

-- ------------------------------------------------------------
-- Agent 定义与工具
-- ------------------------------------------------------------

CREATE TABLE agent_definition (
    id              BIGSERIAL PRIMARY KEY,
    agent_code      VARCHAR(64)  NOT NULL,
    name            VARCHAR(128) NOT NULL,
    description     TEXT,
    system_prompt   TEXT         NOT NULL,
    model_id        BIGINT       NOT NULL,
    react_config    JSONB        NOT NULL DEFAULT '{"maxRounds":10,"timeoutSeconds":120}',
    rag_config      JSONB        NOT NULL DEFAULT '{}',
    status          VARCHAR(16)  NOT NULL DEFAULT 'DRAFT',
    version         INTEGER      NOT NULL DEFAULT 1,
    created_by      BIGINT,
    created_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted         SMALLINT     NOT NULL DEFAULT 0,
    CONSTRAINT uk_agent_code UNIQUE (agent_code),
    CONSTRAINT fk_agent_model FOREIGN KEY (model_id) REFERENCES llm_model (id)
);

CREATE TABLE agent_tool (
    id              BIGSERIAL PRIMARY KEY,
    tool_code       VARCHAR(64)  NOT NULL,
    name            VARCHAR(128) NOT NULL,
    tool_type       VARCHAR(32)  NOT NULL,
    description     TEXT,
    config_schema   JSONB        NOT NULL DEFAULT '{}',
    builtin         BOOLEAN      NOT NULL DEFAULT FALSE,
    status          VARCHAR(16)  NOT NULL DEFAULT 'ACTIVE',
    created_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_agent_tool_code UNIQUE (tool_code)
);

CREATE TABLE agent_tool_binding (
    id              BIGSERIAL PRIMARY KEY,
    agent_id        BIGINT NOT NULL,
    tool_id         BIGINT NOT NULL,
    tool_config     JSONB  NOT NULL DEFAULT '{}',
    sort_order      INTEGER NOT NULL DEFAULT 0,
    created_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_agent_tool UNIQUE (agent_id, tool_id),
    CONSTRAINT fk_binding_agent FOREIGN KEY (agent_id) REFERENCES agent_definition (id),
    CONSTRAINT fk_binding_tool FOREIGN KEY (tool_id) REFERENCES agent_tool (id)
);

-- ------------------------------------------------------------
-- 知识库
-- ------------------------------------------------------------

CREATE TABLE knowledge_base (
    id                  BIGSERIAL PRIMARY KEY,
    kb_code             VARCHAR(64)  NOT NULL,
    name                VARCHAR(128) NOT NULL,
    description         TEXT,
    embedding_model     VARCHAR(64)  NOT NULL DEFAULT 'text-embedding-3-small',
    embedding_dimension INTEGER      NOT NULL DEFAULT 1536,
    split_config        JSONB        NOT NULL DEFAULT '{"chunkSize":512,"chunkOverlap":64}',
    status              VARCHAR(16)  NOT NULL DEFAULT 'ACTIVE',
    document_count      INTEGER      NOT NULL DEFAULT 0,
    chunk_count         INTEGER      NOT NULL DEFAULT 0,
    created_by          BIGINT,
    created_at          TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at          TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted             SMALLINT     NOT NULL DEFAULT 0,
    CONSTRAINT uk_kb_code UNIQUE (kb_code)
);

CREATE TABLE agent_knowledge_binding (
    id              BIGSERIAL PRIMARY KEY,
    agent_id        BIGINT NOT NULL,
    kb_id           BIGINT NOT NULL,
    top_k           INTEGER NOT NULL DEFAULT 5,
    score_threshold NUMERIC(5,4) DEFAULT 0.7,
    created_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_agent_kb UNIQUE (agent_id, kb_id),
    CONSTRAINT fk_akb_agent FOREIGN KEY (agent_id) REFERENCES agent_definition (id),
    CONSTRAINT fk_akb_kb FOREIGN KEY (kb_id) REFERENCES knowledge_base (id)
);

CREATE TABLE knowledge_document (
    id                  BIGSERIAL PRIMARY KEY,
    kb_id               BIGINT       NOT NULL,
    file_name           VARCHAR(256) NOT NULL,
    file_type           VARCHAR(32)  NOT NULL,
    file_size           BIGINT,
    storage_path        VARCHAR(512) NOT NULL,
    content_hash        VARCHAR(64),
    vectorize_status    VARCHAR(16)  NOT NULL DEFAULT 'PENDING',
    chunk_count         INTEGER      NOT NULL DEFAULT 0,
    error_message       TEXT,
    created_by          BIGINT,
    created_at          TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at          TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted             SMALLINT     NOT NULL DEFAULT 0,
    CONSTRAINT fk_doc_kb FOREIGN KEY (kb_id) REFERENCES knowledge_base (id)
);

CREATE INDEX idx_knowledge_document_kb ON knowledge_document (kb_id) WHERE deleted = 0;

CREATE TABLE knowledge_chunk (
    id              BIGSERIAL PRIMARY KEY,
    kb_id           BIGINT  NOT NULL,
    document_id     BIGINT  NOT NULL,
    chunk_index     INTEGER NOT NULL,
    content         TEXT    NOT NULL,
    token_count     INTEGER,
    embedding       vector(1536),
    content_tsv     tsvector,
    metadata        JSONB   NOT NULL DEFAULT '{}',
    created_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_chunk_doc FOREIGN KEY (document_id) REFERENCES knowledge_document (id),
    CONSTRAINT fk_chunk_kb FOREIGN KEY (kb_id) REFERENCES knowledge_base (id)
);

CREATE INDEX idx_knowledge_chunk_kb ON knowledge_chunk (kb_id);
CREATE INDEX idx_knowledge_chunk_doc ON knowledge_chunk (document_id, chunk_index);
CREATE INDEX idx_knowledge_chunk_embedding ON knowledge_chunk
    USING hnsw (embedding vector_cosine_ops) WITH (m = 16, ef_construction = 64);
CREATE INDEX idx_knowledge_chunk_tsv ON knowledge_chunk USING GIN (content_tsv);

-- ------------------------------------------------------------
-- 对话与推理追踪
-- ------------------------------------------------------------

CREATE TABLE conversation (
    id              BIGSERIAL PRIMARY KEY,
    session_id      VARCHAR(64)  NOT NULL,
    agent_id        BIGINT       NOT NULL,
    user_id         BIGINT,
    title           VARCHAR(256),
    status          VARCHAR(16)  NOT NULL DEFAULT 'ACTIVE',
    total_tokens    INTEGER      NOT NULL DEFAULT 0,
    message_count   INTEGER      NOT NULL DEFAULT 0,
    started_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    ended_at        TIMESTAMP,
    created_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_conversation_session UNIQUE (session_id),
    CONSTRAINT fk_conv_agent FOREIGN KEY (agent_id) REFERENCES agent_definition (id),
    CONSTRAINT fk_conv_user FOREIGN KEY (user_id) REFERENCES sys_user (id)
);

CREATE INDEX idx_conversation_user ON conversation (user_id, started_at DESC);

CREATE TABLE conversation_message (
    id                  BIGSERIAL PRIMARY KEY,
    conversation_id     BIGINT       NOT NULL,
    role                VARCHAR(16)  NOT NULL,
    content             TEXT,
    tool_calls          JSONB,
    tool_call_id        VARCHAR(64),
    prompt_tokens       INTEGER      DEFAULT 0,
    completion_tokens   INTEGER      DEFAULT 0,
    sequence_no         INTEGER      NOT NULL,
    created_at          TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_msg_conv FOREIGN KEY (conversation_id) REFERENCES conversation (id)
);

CREATE INDEX idx_conv_message_seq ON conversation_message (conversation_id, sequence_no);

CREATE TABLE agent_trace_step (
    id                  BIGSERIAL PRIMARY KEY,
    conversation_id     BIGINT       NOT NULL,
    message_id          BIGINT,
    step_no             INTEGER      NOT NULL,
    step_type           VARCHAR(32)  NOT NULL,
    step_name           VARCHAR(128),
    input_data          JSONB,
    output_data         JSONB,
    duration_ms         INTEGER,
    status              VARCHAR(16)  NOT NULL DEFAULT 'SUCCESS',
    error_message       TEXT,
    created_at          TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_trace_conv FOREIGN KEY (conversation_id) REFERENCES conversation (id)
);

CREATE INDEX idx_trace_conv ON agent_trace_step (conversation_id, step_no);

-- ------------------------------------------------------------
-- Token 用量统计（仪表盘）
-- ------------------------------------------------------------

CREATE TABLE token_usage_stat (
    id                  BIGSERIAL PRIMARY KEY,
    stat_date           DATE         NOT NULL,
    agent_id            BIGINT,
    model_id            BIGINT,
    prompt_tokens       BIGINT       NOT NULL DEFAULT 0,
    completion_tokens   BIGINT       NOT NULL DEFAULT 0,
    total_tokens        BIGINT       NOT NULL DEFAULT 0,
    request_count       INTEGER      NOT NULL DEFAULT 0,
    success_count       INTEGER      NOT NULL DEFAULT 0,
    failure_count       INTEGER      NOT NULL DEFAULT 0,
    total_latency_ms    BIGINT       NOT NULL DEFAULT 0,
    created_at          TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at          TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_token_stat UNIQUE (stat_date, agent_id, model_id)
);

CREATE INDEX idx_token_stat_date ON token_usage_stat (stat_date DESC);

-- ------------------------------------------------------------
-- 工作流编排
-- ------------------------------------------------------------

CREATE TABLE workflow_definition (
    id              BIGSERIAL PRIMARY KEY,
    workflow_code   VARCHAR(64)  NOT NULL,
    name            VARCHAR(128) NOT NULL,
    description     TEXT,
    dag_definition  JSONB        NOT NULL,
    status          VARCHAR(16)  NOT NULL DEFAULT 'DRAFT',
    version         INTEGER      NOT NULL DEFAULT 1,
    created_by      BIGINT,
    created_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted         SMALLINT     NOT NULL DEFAULT 0,
    CONSTRAINT uk_workflow_code UNIQUE (workflow_code)
);

CREATE TABLE workflow_execution (
    id              BIGSERIAL PRIMARY KEY,
    workflow_id     BIGINT       NOT NULL,
    execution_id    VARCHAR(64)  NOT NULL,
    status          VARCHAR(16)  NOT NULL DEFAULT 'RUNNING',
    context         JSONB        NOT NULL DEFAULT '{}',
    result          JSONB,
    error_message   TEXT,
    started_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    finished_at     TIMESTAMP,
    created_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_workflow_exec UNIQUE (execution_id),
    CONSTRAINT fk_wf_exec_def FOREIGN KEY (workflow_id) REFERENCES workflow_definition (id)
);

CREATE INDEX idx_workflow_exec_status ON workflow_execution (status, started_at DESC);

-- ------------------------------------------------------------
-- 初始化种子数据
-- ------------------------------------------------------------

INSERT INTO sys_role (role_code, role_name, description) VALUES
    ('SUPER_ADMIN', '超级管理员', '拥有全部权限'),
    ('ADMIN',       '管理员',     '管理 Agent、知识库、模型'),
    ('OPERATOR',    '运营人员',   '查看监控、管理对话'),
    ('VIEWER',      '只读用户',   '仅查看权限');

INSERT INTO sys_permission (perm_code, resource, action, description) VALUES
    ('agent:read',    'agent',    'read',    '查看 Agent'),
    ('agent:create',  'agent',    'create',  '创建 Agent'),
    ('agent:update',  'agent',    'update',  '更新 Agent'),
    ('agent:delete',  'agent',    'delete',  '删除 Agent'),
    ('agent:debug',   'agent',    'debug',   '在线调试 Agent'),
    ('kb:read',       'knowledge','read',    '查看知识库'),
    ('kb:create',     'knowledge','create',  '创建知识库'),
    ('kb:update',     'knowledge','update',  '更新知识库'),
    ('kb:delete',     'knowledge','delete',  '删除知识库'),
    ('kb:upload',     'knowledge','upload',  '上传文档'),
    ('conv:read',     'conversation','read', '查看对话'),
    ('model:read',    'model',    'read',    '查看模型'),
    ('model:create',  'model',    'create',  '创建模型配置'),
    ('model:update',  'model',    'update',  '更新模型配置'),
    ('model:delete',  'model',    'delete',  '删除模型配置'),
    ('model:test',    'model',    'test',    '测试模型连通性'),
    ('user:read',     'user',     'read',    '查看用户'),
    ('user:create',   'user',     'create',  '创建用户'),
    ('user:update',   'user',     'update',  '更新用户'),
    ('user:delete',   'user',     'delete',  '删除用户'),
    ('role:read',     'role',     'read',    '查看角色'),
    ('role:manage',   'role',     'manage',  '管理角色权限'),
    ('audit:read',    'audit',    'read',    '查看审计日志'),
    ('dashboard:read','dashboard','read',    '查看仪表盘'),
    ('monitor:read',  'monitor',  'read',    '查看系统监控');

INSERT INTO agent_tool (tool_code, name, tool_type, description, builtin) VALUES
    ('http_request', 'HTTP 请求',   'HTTP',       '发送 HTTP/HTTPS 请求', TRUE),
    ('sql_query',    'SQL 查询',    'SQL',        '执行只读 SQL 查询',  TRUE),
    ('calculator',   '计算器',      'CALCULATOR', '数学表达式计算',     TRUE),
    ('web_search',   '网络搜索',    'SEARCH',     '互联网信息检索',     TRUE);

-- 密码: Admin@123 (BCrypt, cost=10) - 第二阶段 Security 实现时生效
INSERT INTO sys_user (username, password_hash, email, nickname, status) VALUES
    ('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', 'admin@agent-platform.local', '超级管理员', 'ACTIVE');

INSERT INTO sys_user_role (user_id, role_id)
    SELECT u.id, r.id FROM sys_user u, sys_role r
    WHERE u.username = 'admin' AND r.role_code = 'SUPER_ADMIN';

INSERT INTO sys_role_permission (role_id, permission_id)
    SELECT r.id, p.id FROM sys_role r, sys_permission p
    WHERE r.role_code = 'SUPER_ADMIN';
