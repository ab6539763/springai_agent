package com.enterprise.agent.admin.service;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.enterprise.agent.admin.dto.auth.LoginRequest;
import com.enterprise.agent.admin.dto.auth.LoginResponse;
import com.enterprise.agent.admin.entity.SysUser;
import com.enterprise.agent.admin.mapper.SysUserMapper;
import com.enterprise.agent.admin.security.JwtTokenProvider;
import com.enterprise.agent.admin.security.SecurityUserDetails;
import com.enterprise.agent.admin.security.SecurityUserDetailsService;
import com.enterprise.agent.common.constant.PlatformConstants;
import com.enterprise.agent.common.enums.ErrorCode;
import com.enterprise.agent.common.enums.UserStatus;
import com.enterprise.agent.common.exception.BizException;
import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.concurrent.TimeUnit;

/**
 * 认证服务：登录、刷新令牌、登出。
 *
 * @author Enterprise Agent Platform
 * @since 1.0.0
 */
@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;
    private final SecurityUserDetailsService userDetailsService;
    private final SysUserMapper sysUserMapper;
    private final StringRedisTemplate stringRedisTemplate;

    @Transactional
    public LoginResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));
        SecurityUserDetails userDetails = (SecurityUserDetails) authentication.getPrincipal();
        if (!UserStatus.ACTIVE.getCode().equals(userDetails.getStatus())) {
            throw new BizException(ErrorCode.USER_DISABLED);
        }
        return buildTokenResponse(userDetails, true);
    }

    public LoginResponse refresh(String refreshToken) {
        Claims claims = jwtTokenProvider.parseToken(refreshToken);
        if (!jwtTokenProvider.isRefreshToken(claims)) {
            throw new BizException(ErrorCode.REFRESH_TOKEN_INVALID);
        }
        String tokenId = jwtTokenProvider.getTokenId(claims);
        Long userId = jwtTokenProvider.getUserId(claims);
        String redisKey = refreshTokenKey(userId, tokenId);
        String stored = stringRedisTemplate.opsForValue().get(redisKey);
        if (stored == null || !stored.equals(refreshToken)) {
            throw new BizException(ErrorCode.REFRESH_TOKEN_INVALID);
        }
        SecurityUserDetails userDetails = userDetailsService.loadUserById(userId);
        return buildTokenResponse(userDetails, false);
    }

    public void logout(String refreshToken) {
        if (refreshToken == null || refreshToken.isBlank()) {
            return;
        }
        try {
            Claims claims = jwtTokenProvider.parseToken(refreshToken);
            if (jwtTokenProvider.isRefreshToken(claims)) {
                stringRedisTemplate.delete(refreshTokenKey(
                        jwtTokenProvider.getUserId(claims),
                        jwtTokenProvider.getTokenId(claims)));
            }
        } catch (BizException ignored) {
            // 登出时忽略无效令牌
        }
    }

    public LoginResponse.UserProfile currentUser(SecurityUserDetails userDetails) {
        return toUserProfile(userDetails);
    }

    private LoginResponse buildTokenResponse(SecurityUserDetails userDetails, boolean updateLoginTime) {
        String accessToken = jwtTokenProvider.generateAccessToken(userDetails);
        String refreshToken = jwtTokenProvider.generateRefreshToken(userDetails);
        Claims refreshClaims = jwtTokenProvider.parseToken(refreshToken);
        String refreshKey = refreshTokenKey(userDetails.getUserId(), jwtTokenProvider.getTokenId(refreshClaims));
        stringRedisTemplate.opsForValue().set(
                refreshKey,
                refreshToken,
                jwtTokenProvider.getRefreshTokenExpireSeconds(),
                TimeUnit.SECONDS);

        if (updateLoginTime) {
            sysUserMapper.update(null, new LambdaUpdateWrapper<SysUser>()
                    .eq(SysUser::getId, userDetails.getUserId())
                    .set(SysUser::getLastLoginAt, LocalDateTime.now()));
        }

        return LoginResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .expiresIn(jwtTokenProvider.getAccessTokenExpireSeconds())
                .refreshExpiresIn(jwtTokenProvider.getRefreshTokenExpireSeconds())
                .user(toUserProfile(userDetails))
                .build();
    }

    private LoginResponse.UserProfile toUserProfile(SecurityUserDetails userDetails) {
        return LoginResponse.UserProfile.builder()
                .id(userDetails.getUserId())
                .username(userDetails.getUsername())
                .roles(userDetails.getRoleCodes())
                .permissions(userDetails.getPermissionCodes())
                .build();
    }

    private String refreshTokenKey(Long userId, String tokenId) {
        return PlatformConstants.REFRESH_TOKEN_PREFIX + userId + ":" + tokenId;
    }
}
