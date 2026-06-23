-- 第五阶段：工作流编排权限与示例工作流

INSERT INTO sys_permission (perm_code, resource, action, description) VALUES
    ('workflow:read',    'workflow', 'read',    '查看工作流'),
    ('workflow:create',  'workflow', 'create',  '创建工作流'),
    ('workflow:update',  'workflow', 'update',  '更新工作流'),
    ('workflow:delete',  'workflow', 'delete',  '删除工作流'),
    ('workflow:execute', 'workflow', 'execute', '执行工作流');

INSERT INTO sys_role_permission (role_id, permission_id)
SELECT r.id, p.id
FROM sys_role r, sys_permission p
WHERE r.role_code IN ('SUPER_ADMIN', 'ADMIN')
  AND p.perm_code LIKE 'workflow:%';

INSERT INTO workflow_definition (workflow_code, name, description, dag_definition, status, version, created_by)
VALUES (
    'qa-router-demo',
    '问答路由示例',
    '根据问题类型路由到计算或通用回答（串行 + 条件分支）',
    '{
      "version": 1,
      "entry": "classify",
      "nodes": {
        "classify": {
          "type": "AGENT",
          "agentCode": "default-assistant",
          "messageTemplate": "请判断下列问题是否需要数学计算，仅回答「需要计算」或「不需要计算」：{{input.question}}",
          "next": "route"
        },
        "route": {
          "type": "CONDITION",
          "source": "steps.classify.output",
          "operator": "CONTAINS",
          "value": "需要计算",
          "trueNext": "calculate",
          "falseNext": "answer"
        },
        "calculate": {
          "type": "AGENT",
          "agentCode": "default-assistant",
          "messageTemplate": "请计算并回答：{{input.question}}",
          "next": "end"
        },
        "answer": {
          "type": "AGENT",
          "agentCode": "default-assistant",
          "messageTemplate": "请回答：{{input.question}}",
          "next": "end"
        },
        "end": {
          "type": "END"
        }
      }
    }',
    'ACTIVE',
    1,
    (SELECT id FROM sys_user WHERE username = 'admin' LIMIT 1)
);
