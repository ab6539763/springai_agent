package com.enterprise.agent.orchestrator.workflow.template;

import com.enterprise.agent.orchestrator.workflow.model.StepResult;
import com.enterprise.agent.orchestrator.workflow.model.WorkflowContext;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 消息模板解析器，支持 input / steps 变量替换。
 *
 * @author Enterprise Agent Platform
 * @since 1.0.0
 */
@Component
public class MessageTemplateResolver {

    private static final Pattern VARIABLE_PATTERN = Pattern.compile("\\{\\{\\s*([a-zA-Z0-9_.]+)\\s*}}");

    public String resolve(String template, WorkflowContext context) {
        if (!StringUtils.hasText(template)) {
            return "";
        }
        Matcher matcher = VARIABLE_PATTERN.matcher(template);
        StringBuilder sb = new StringBuilder();
        while (matcher.find()) {
            String replacement = resolveVariable(matcher.group(1), context);
            matcher.appendReplacement(sb, Matcher.quoteReplacement(replacement));
        }
        matcher.appendTail(sb);
        return sb.toString();
    }

    private String resolveVariable(String path, WorkflowContext context) {
        if (path.startsWith("input.")) {
            String key = path.substring("input.".length());
            Object value = context.getInput().get(key);
            return value == null ? "" : value.toString();
        }
        if (path.startsWith("steps.")) {
            String remain = path.substring("steps.".length());
            int dot = remain.indexOf('.');
            if (dot <= 0) {
                return "";
            }
            String nodeId = remain.substring(0, dot);
            String field = remain.substring(dot + 1);
            StepResult step = context.getSteps().get(nodeId);
            if (step == null) {
                return "";
            }
            return switch (field) {
                case "output" -> step.getOutput() == null ? "" : step.getOutput();
                case "agentCode" -> step.getAgentCode() == null ? "" : step.getAgentCode();
                default -> "";
            };
        }
        return "";
    }

    public String resolveSource(String source, WorkflowContext context) {
        if (!StringUtils.hasText(source)) {
            return "";
        }
        if (source.startsWith("{{") && source.endsWith("}}")) {
            return resolve(source, context);
        }
        if (source.startsWith("steps.")) {
            return resolveVariable(source, context);
        }
        if (source.startsWith("input.")) {
            return resolveVariable(source, context);
        }
        return source;
    }
}
