package com.example.spring.ai.demo.logging;

import com.alibaba.cloud.ai.graph.NodeOutput;
import com.alibaba.cloud.ai.graph.RunnableConfig;
import com.alibaba.cloud.ai.graph.streaming.OutputType;
import com.alibaba.cloud.ai.graph.streaming.StreamingOutput;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.ToolResponseMessage;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicInteger;

@Component
public class AgentExecutionTraceLogger {

    private static final Logger logger = LoggerFactory.getLogger(AgentExecutionTraceLogger.class);

    private static final int MAX_LOG_LENGTH = 1200;

    private final ConcurrentMap<String, AtomicInteger> stepCounters = new ConcurrentHashMap<>();

    public void start(String threadId, String userMessage) {
        stepCounters.put(threadId, new AtomicInteger());
        logger.info("========== ReactAgent 执行轨迹开始 ==========");
        logger.info("[threadId={}] 用户输入: {}", threadId, abbreviate(userMessage));
    }

    public void logNode(String threadId, NodeOutput output) {
        if (output == null || output.isSTART() || output.isEND()) {
            return;
        }

        OutputType outputType = resolveOutputType(output);
        if (outputType == null) {
            return;
        }

        switch (outputType) {
            case AGENT_MODEL_FINISHED -> logModelFinished(threadId, resolveMessage(output));
            case AGENT_TOOL_FINISHED -> logToolFinished(threadId, resolveMessage(output));
            case AGENT_HOOK_FINISHED -> logStep(threadId, "执行", "Hook 节点完成: " + output.node());
            default -> {
                // Streaming chunks are intentionally skipped here to keep the console trace readable.
            }
        }
    }

    public void finish(String threadId, String response) {
        logger.info("[threadId={}] ReactAgent 最终输出: {}", threadId, abbreviate(response));
        logger.info("========== ReactAgent 执行轨迹结束 ==========");
        stepCounters.remove(threadId);
    }

    public void error(String threadId, Exception exception) {
        logger.error("[threadId={}] ReactAgent 执行失败: {}", threadId, exception.getMessage(), exception);
        logger.info("========== ReactAgent 执行轨迹结束 ==========");
        stepCounters.remove(threadId);
    }

    private void logModelFinished(String threadId, Optional<Message> message) {
        if (message.isEmpty()) {
            logStep(threadId, "思考", "模型推理完成，但没有返回可展示消息");
            return;
        }

        Message value = message.get();
        if (value instanceof AssistantMessage assistantMessage) {
            if (assistantMessage.hasToolCalls()) {
                logStep(threadId, "思考", modelThoughtSummary(assistantMessage));
                for (AssistantMessage.ToolCall toolCall : assistantMessage.getToolCalls()) {
                    logStep(threadId, "行动", "调用工具 " + toolCall.name() + "，参数: "
                            + abbreviate(toolCall.arguments()));
                }
            }
            else {
                logStep(threadId, "思考", "模型结合上下文生成最终回答");
                logStep(threadId, "行动", "最终回答: " + abbreviate(assistantMessage.getText()));
            }
            return;
        }

        logStep(threadId, "思考", abbreviate(value.getText()));
    }

    private void logToolFinished(String threadId, Optional<Message> message) {
        if (message.isEmpty()) {
            logStep(threadId, "执行", "工具节点完成，但没有返回可展示结果");
            return;
        }

        Message value = message.get();
        if (value instanceof ToolResponseMessage toolResponseMessage) {
            List<ToolResponseMessage.ToolResponse> responses = toolResponseMessage.getResponses();
            if (responses == null || responses.isEmpty()) {
                logStep(threadId, "执行", "工具执行完成，但结果为空");
                return;
            }

            for (ToolResponseMessage.ToolResponse response : responses) {
                logStep(threadId, "执行", "工具 " + response.name() + " 返回: "
                        + abbreviate(response.responseData()));
            }
            return;
        }

        logStep(threadId, "执行", abbreviate(value.getText()));
    }

    private String modelThoughtSummary(AssistantMessage assistantMessage) {
        if (StringUtils.hasText(assistantMessage.getText())) {
            return abbreviate(assistantMessage.getText());
        }
        return "模型判断需要借助工具获取信息";
    }

    private Optional<Message> resolveMessage(NodeOutput output) {
        if (output instanceof StreamingOutput<?> streamingOutput && streamingOutput.message() != null) {
            return Optional.of(streamingOutput.message());
        }

        return output.state()
                .<List<Message>>value("messages")
                .filter(messages -> !messages.isEmpty())
                .map(messages -> messages.get(messages.size() - 1));
    }

    private OutputType resolveOutputType(NodeOutput output) {
        if (output instanceof StreamingOutput<?> streamingOutput && streamingOutput.getOutputType() != null) {
            return streamingOutput.getOutputType();
        }

        String node = output.node();
        if (!StringUtils.hasText(node)) {
            return null;
        }

        if (node.startsWith(RunnableConfig.AGENT_MODEL_NAME)) {
            return OutputType.AGENT_MODEL_FINISHED;
        }
        if (node.startsWith(RunnableConfig.AGENT_TOOL_NAME)) {
            return OutputType.AGENT_TOOL_FINISHED;
        }
        if (node.startsWith(RunnableConfig.AGENT_HOOK_NAME_PREFIX)) {
            return OutputType.AGENT_HOOK_FINISHED;
        }
        return null;
    }

    private void logStep(String threadId, String stage, String detail) {
        int step = stepCounters.computeIfAbsent(threadId, key -> new AtomicInteger()).incrementAndGet();
        logger.info("[threadId={}] {}. {} -> {}", threadId, step, stage, abbreviate(detail));
    }

    private String abbreviate(String value) {
        if (!StringUtils.hasText(value)) {
            return "";
        }

        String normalized = value.replaceAll("\\s+", " ").trim();
        if (normalized.length() <= MAX_LOG_LENGTH) {
            return normalized;
        }
        return normalized.substring(0, MAX_LOG_LENGTH) + "...";
    }

}
