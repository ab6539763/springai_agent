package com.enterprise.agent.common.result;

import com.enterprise.agent.common.enums.ErrorCode;
import com.enterprise.agent.common.util.TraceIdUtils;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.Instant;

/**
 * 统一 API 返回结构。
 *
 * @param <T> 业务数据类型
 * @author Enterprise Agent Platform
 * @since 1.0.0
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Result<T> implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 业务状态码，0 表示成功 */
    private int code;

    /** 提示信息 */
    private String message;

    /** 业务数据 */
    private T data;

    /** 请求追踪 ID */
    private String traceId;

    /** 响应时间戳（UTC） */
    private Instant timestamp;

    public static <T> Result<T> success(T data) {
        Result<T> result = new Result<>();
        result.setCode(ErrorCode.SUCCESS.getCode());
        result.setMessage(ErrorCode.SUCCESS.getMessage());
        result.setData(data);
        result.setTraceId(TraceIdUtils.currentTraceId());
        result.setTimestamp(Instant.now());
        return result;
    }

    public static <T> Result<T> success() {
        return success(null);
    }

    public static <T> Result<T> fail(ErrorCode errorCode) {
        return fail(errorCode.getCode(), errorCode.getMessage());
    }

    public static <T> Result<T> fail(ErrorCode errorCode, String message) {
        return fail(errorCode.getCode(), message);
    }

    public static <T> Result<T> fail(int code, String message) {
        Result<T> result = new Result<>();
        result.setCode(code);
        result.setMessage(message);
        result.setTraceId(TraceIdUtils.currentTraceId());
        result.setTimestamp(Instant.now());
        return result;
    }

    @JsonIgnore
    public boolean isSuccess() {
        return ErrorCode.SUCCESS.getCode() == this.code;
    }
}
