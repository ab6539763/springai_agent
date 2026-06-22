# Nacos 配置中心接入说明

## 原则

- **业务配置**（LLM 模型、Agent 定义、限流参数等）统一由 **Nacos** 管理
- **不使用 Kubernetes ConfigMap** 承载业务配置
- K8s 仅部署应用实例，通过环境变量注入 Nacos 连接信息（`NACOS_SERVER`、`NACOS_NAMESPACE`）

## DataId 规划

| DataId | Group | 说明 |
|--------|-------|------|
| `agent-platform.yaml` | AGENT_PLATFORM | 平台级配置 |
| `agent-llm.yaml` | AGENT_PLATFORM | 多模型 LLM 配置 |
| `agent-agents.yaml` | AGENT_PLATFORM | Agent 声明式定义 |

## 本地开发

1. `docker compose up -d` 启动 Nacos（端口 8848）
2. 登录 Nacos 控制台，将 `deploy/nacos/*.yaml` 内容创建为对应配置
3. 启动应用，自动 `optional:nacos:` 导入并监听变更

## 热刷新

修改 Nacos 配置发布后，应用通过 `RefreshEvent` 自动刷新：

- `LlmModelRegistry` — 模型热切换
- `AgentRegistry` — Agent 定义热更新

## 兜底策略

`application.yml` 内置本地兜底配置，Nacos 不可用时仍可启动（Mock 模型 + 默认 Agent）。
