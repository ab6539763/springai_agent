package com.enterprise.agent.common.exception;

import com.enterprise.agent.common.enums.ErrorCode;
import lombok.Getter;

/**
 * 业务异常，由全局异常处理器统一转换为 {@code Result} 响应。
 *
 * @author Enterprise Agent Platform
 * @since 1.0.0
 */
@Getter
public class BizException extends RuntimeException {

    private final int code;

    public BizException(ErrorCode errorCode) {
        super(errorCode.getMessage());
        this.code = errorCode.getCode();
    }

    public BizException(ErrorCode errorCode, String message) {
        super(message);
        this.code = errorCode.getCode();
    }

    public BizException(int code, String message) {
        super(message);
        this.code = code;
    }
}
