package com.enterprise.agent.admin.security;

import com.enterprise.agent.common.constant.PlatformConstants;
import com.enterprise.agent.common.result.Result;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * 认证/鉴权失败时的 JSON 响应处理器。
 *
 * @author Enterprise Agent Platform
 * @since 1.0.0
 */
@Component
@RequiredArgsConstructor
public class RestAuthenticationEntryPoint implements AuthenticationEntryPoint, AccessDeniedHandler {

    private final ObjectMapper objectMapper;

    @Override
    public void commence(HttpServletRequest request,
                         HttpServletResponse response,
                         AuthenticationException authException) throws IOException {
        writeError(response, 401, com.enterprise.agent.common.enums.ErrorCode.UNAUTHORIZED.getCode(),
                com.enterprise.agent.common.enums.ErrorCode.UNAUTHORIZED.getMessage());
    }

    @Override
    public void handle(HttpServletRequest request,
                       HttpServletResponse response,
                       AccessDeniedException accessDeniedException) throws IOException {
        writeError(response, 403, com.enterprise.agent.common.enums.ErrorCode.FORBIDDEN.getCode(),
                com.enterprise.agent.common.enums.ErrorCode.FORBIDDEN.getMessage());
    }

    private void writeError(HttpServletResponse response, int httpStatus, int code, String message) throws IOException {
        response.setStatus(httpStatus);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setHeader(PlatformConstants.TRACE_ID_HEADER,
                org.slf4j.MDC.get(PlatformConstants.MDC_TRACE_ID_KEY));
        objectMapper.writeValue(response.getWriter(), Result.fail(code, message));
    }
}
