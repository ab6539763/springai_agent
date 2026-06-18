package com.enterprise.agent.admin.security;

import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;
import java.util.stream.Stream;

/**
 * Spring Security 用户详情实现。
 *
 * @author Enterprise Agent Platform
 * @since 1.0.0
 */
@Getter
public class SecurityUserDetails implements UserDetails {

    private final Long userId;
    private final String username;
    private final String password;
    private final String status;
    private final List<String> roleCodes;
    private final List<String> permissionCodes;

    public SecurityUserDetails(Long userId,
                               String username,
                               String password,
                               String status,
                               List<String> roleCodes,
                               List<String> permissionCodes) {
        this.userId = userId;
        this.username = username;
        this.password = password;
        this.status = status;
        this.roleCodes = roleCodes;
        this.permissionCodes = permissionCodes;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        Stream<SimpleGrantedAuthority> roles = roleCodes.stream()
                .map(code -> new SimpleGrantedAuthority("ROLE_" + code));
        Stream<SimpleGrantedAuthority> permissions = permissionCodes.stream()
                .map(SimpleGrantedAuthority::new);
        return Stream.concat(roles, permissions).toList();
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return username;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return !"LOCKED".equals(status);
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return "ACTIVE".equals(status);
    }
}
