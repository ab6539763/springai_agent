package com.enterprise.agent.core.tool.builtin;

import com.enterprise.agent.core.tool.AgentTool;
import com.enterprise.agent.core.tool.ToolExecutionContext;
import com.enterprise.agent.core.tool.ToolResult;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.Duration;
import java.util.Map;

/**
 * 内置 HTTP 请求工具。
 *
 * @author Enterprise Agent Platform
 * @since 1.0.0
 */
@Component
public class HttpRequestTool implements AgentTool {

    private final WebClient webClient = WebClient.builder()
            .codecs(configurer -> configurer.defaultCodecs().maxInMemorySize(512 * 1024))
            .build();

    @Override
    public String getCode() {
        return "http_request";
    }

    @Override
    public String getName() {
        return "HTTP 请求";
    }

    @Override
    public String getDescription() {
        return "发送 HTTP 请求，参数 url(必填)、method(可选,默认GET)、body(可选)";
    }

    @Override
    public ToolResult execute(ToolExecutionContext context, Map<String, Object> arguments) {
        long start = System.currentTimeMillis();
        try {
            Object urlObj = arguments.get("url");
            if (urlObj == null) {
                return ToolResult.failure("缺少参数 url", System.currentTimeMillis() - start);
            }
            String url = urlObj.toString();
            if (url.contains("127.0.0.1") || url.contains("localhost")) {
                return ToolResult.failure("禁止访问内网地址", System.currentTimeMillis() - start);
            }
            String method = arguments.getOrDefault("method", "GET").toString().toUpperCase();
            String body = arguments.get("body") == null ? null : arguments.get("body").toString();

            WebClient.RequestBodySpec spec = webClient.method(HttpMethod.valueOf(method)).uri(url);
            String response = (body == null ? spec : spec.bodyValue(body))
                    .retrieve()
                    .bodyToMono(String.class)
                    .timeout(Duration.ofSeconds(15))
                    .block();
            String truncated = response != null && response.length() > 4000
                    ? response.substring(0, 4000) + "...(truncated)"
                    : response;
            return ToolResult.success(truncated, System.currentTimeMillis() - start);
        } catch (Exception ex) {
            return ToolResult.failure(ex.getMessage(), System.currentTimeMillis() - start);
        }
    }
}
