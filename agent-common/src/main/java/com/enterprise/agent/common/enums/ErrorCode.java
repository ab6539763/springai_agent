package com.enterprise.agent.common.enums;

import lombok.Getter;

/**
 * 统一业务错误码。
 * <p>
 * 错误码规则：HTTP 状态码映射 + 4 位业务序号。
 * </p>
 *
 * @author Enterprise Agent Platform
 * @since 1.0.0
 */
@Getter
public enum ErrorCode {

    SUCCESS(0, "操作成功"),

    BAD_REQUEST(40000, "请求参数错误"),
    VALIDATION_ERROR(40001, "参数校验失败"),
    UNAUTHORIZED(40100, "未认证，请先登录"),
    TOKEN_EXPIRED(40101, "令牌已过期"),
    TOKEN_INVALID(40102, "令牌无效"),
    FORBIDDEN(40300, "无访问权限"),
    NOT_FOUND(40400, "资源不存在"),
    METHOD_NOT_ALLOWED(40500, "请求方法不支持"),
    CONFLICT(40900, "资源冲突"),
    TOO_MANY_REQUESTS(42900, "请求过于频繁，请稍后重试"),

    INTERNAL_ERROR(50000, "系统内部错误"),
    SERVICE_UNAVAILABLE(50300, "服务暂不可用"),

    USER_NOT_FOUND(10001, "用户不存在"),
    USER_DISABLED(10002, "用户已被禁用"),
    USERNAME_EXISTS(10003, "用户名已存在"),
    PASSWORD_INCORRECT(10004, "用户名或密码错误"),
    REFRESH_TOKEN_INVALID(10005, "刷新令牌无效"),

    LLM_MODEL_NOT_FOUND(20001, "LLM 模型不存在或未启用"),
    LLM_CALL_FAILED(20002, "LLM 调用失败"),

    AGENT_NOT_FOUND(30001, "Agent 不存在或未启用"),
    AGENT_EXECUTION_TIMEOUT(30002, "Agent 执行超时"),
    AGENT_MAX_ROUNDS_EXCEEDED(30003, "Agent 推理超过最大轮次"),
    TOOL_NOT_FOUND(30004, "工具不存在"),
    TOOL_EXECUTION_ERROR(30005, "工具执行失败"),

    KB_NOT_FOUND(41001, "知识库不存在"),
    KB_CODE_EXISTS(41002, "知识库编码已存在"),
    DOCUMENT_NOT_FOUND(41003, "文档不存在"),
    DOCUMENT_UPLOAD_FAILED(41004, "文档上传失败"),
    INGESTION_FAILED(41005, "文档向量化失败"),
    RETRIEVAL_FAILED(41006, "检索失败"),

    WORKFLOW_NOT_FOUND(42001, "工作流不存在"),
    WORKFLOW_CODE_EXISTS(42002, "工作流编码已存在"),
    WORKFLOW_EXECUTION_NOT_FOUND(42003, "工作流执行记录不存在"),
    WORKFLOW_EXECUTION_FAILED(42004, "工作流执行失败"),
    WORKFLOW_DAG_INVALID(42005, "工作流 DAG 定义无效");

    private final int code;
    private final String message;

    ErrorCode(int code, String message) {
        this.code = code;
        this.message = message;
    }
}
