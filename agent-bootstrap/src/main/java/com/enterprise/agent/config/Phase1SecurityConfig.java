package com.enterprise.agent.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

/**
 * 第一阶段临时安全配置：允许所有请求通过。
 * <p>
 * 第二阶段将替换为完整的 JWT + RBAC 鉴权体系。
 * </p>
 *
 * @author Enterprise Agent Platform
 * @since 1.0.0
 */
@Configuration
@EnableWebSecurity
public class Phase1SecurityConfig {

    @Bean
    public SecurityFilterChain phase1SecurityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth.anyRequest().permitAll());
        return http.build();
    }
}
