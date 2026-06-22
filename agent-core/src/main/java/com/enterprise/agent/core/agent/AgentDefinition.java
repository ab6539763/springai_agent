package com.enterprise.agent.core.agent;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 声明式 Agent 定义（支持 Nacos YAML 配置）。
 *
 * @author Enterprise Agent Platform
 * @since 1.0.0
 */
@Data
public class AgentDefinition {

    /** Agent 唯一编码 */
    private String agentCode;

    /** 展示名称 */
    private String name;

    /** 描述 */
    private String description;

    /** 系统 Prompt */
    private String systemPrompt;

    /** 绑定的 LLM 模型编码 */
    private String modelRef;

    /** 绑定的工具编码列表 */
    private List<String> tools = new ArrayList<>();

    /** ReAct 配置 */
    private ReActConfig react = new ReActConfig();

    /** RAG 知识库绑定（可选） */
    private RagBinding rag;

    /** 是否启用 */
    private boolean enabled = true;
}
