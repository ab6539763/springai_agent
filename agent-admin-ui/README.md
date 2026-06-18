# agent-admin-ui

Vue3 + TypeScript + Element Plus + Vite 管理后台前端。

## 状态

**第一阶段**：仅占位模块，定义技术栈与目录规划。完整实现在 **第七阶段**。

## 规划页面

| 路由 | 页面 | 功能 |
|------|------|------|
| `/dashboard` | 仪表盘 | Token 消耗、调用次数、成功率、响应时长 |
| `/agent` | Agent 管理 | CRUD、Prompt 编辑、工具绑定、在线调试 |
| `/knowledge` | 知识库管理 | 文档上传、切片预览、向量化进度、检索测试 |
| `/conversation` | 对话监控 | 会话列表、推理链路追踪 |
| `/model` | 模型管理 | 多模型配置、密钥管理、连通性测试 |
| `/system/user` | 用户管理 | 用户 CRUD |
| `/system/role` | 角色权限 | RBAC 配置 |
| `/system/audit` | 审计日志 | 操作记录查询 |
| `/monitor` | 部署监控 | 服务健康、JVM 指标、接口性能 |

## 技术栈

- Vue 3.5 + Composition API
- TypeScript 5.x
- Element Plus 2.x
- Vite 6.x
- Pinia（状态管理）
- Vue Router 4
- Axios（HTTP 客户端）
- ECharts（图表）

## 开发（第七阶段）

```bash
cd agent-admin-ui
npm install
npm run dev
```

默认代理后端：`http://localhost:8080`
