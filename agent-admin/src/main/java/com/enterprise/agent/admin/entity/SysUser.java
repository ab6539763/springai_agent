package com.enterprise.agent.admin.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 系统用户实体。
 *
 * @author Enterprise Agent Platform
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_user")
public class SysUser extends BaseEntity {

    private String username;
    private String passwordHash;
    private String email;
    private String phone;
    private String nickname;
    private String avatarUrl;
    private String status;
    private LocalDateTime lastLoginAt;
}
