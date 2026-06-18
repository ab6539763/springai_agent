package com.enterprise.agent.admin.security;

import com.enterprise.agent.admin.entity.SysUser;
import com.enterprise.agent.admin.mapper.SysUserMapper;
import com.enterprise.agent.common.enums.ErrorCode;
import com.enterprise.agent.common.exception.BizException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 基于数据库的 UserDetailsService 实现。
 *
 * @author Enterprise Agent Platform
 * @since 1.0.0
 */
@Service
@RequiredArgsConstructor
public class SecurityUserDetailsService implements UserDetailsService {

    private final SysUserMapper sysUserMapper;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        SysUser user = sysUserMapper.selectOne(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<SysUser>()
                        .eq(SysUser::getUsername, username)
        );
        if (user == null) {
            throw new BizException(ErrorCode.USER_NOT_FOUND);
        }
        return buildUserDetails(user);
    }

    public SecurityUserDetails loadUserById(Long userId) {
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null) {
            throw new BizException(ErrorCode.USER_NOT_FOUND);
        }
        return buildUserDetails(user);
    }

    private SecurityUserDetails buildUserDetails(SysUser user) {
        List<String> roleCodes = sysUserMapper.selectRoleCodesByUserId(user.getId());
        List<String> permissionCodes = sysUserMapper.selectPermissionCodesByUserId(user.getId());
        return new SecurityUserDetails(
                user.getId(),
                user.getUsername(),
                user.getPasswordHash(),
                user.getStatus(),
                roleCodes,
                permissionCodes
        );
    }
}
