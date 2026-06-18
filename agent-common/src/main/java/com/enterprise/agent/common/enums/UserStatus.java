package com.enterprise.agent.common.enums;

import lombok.Getter;

/**
 * 用户状态枚举。
 *
 * @author Enterprise Agent Platform
 * @since 1.0.0
 */
@Getter
public enum UserStatus {

    ACTIVE("ACTIVE", "正常"),
    DISABLED("DISABLED", "禁用"),
    LOCKED("LOCKED", "锁定");

    private final String code;
    private final String label;

    UserStatus(String code, String label) {
        this.code = code;
        this.label = label;
    }

    public static UserStatus fromCode(String code) {
        for (UserStatus status : values()) {
            if (status.code.equals(code)) {
                return status;
            }
        }
        throw new IllegalArgumentException("Unknown user status: " + code);
    }
}
