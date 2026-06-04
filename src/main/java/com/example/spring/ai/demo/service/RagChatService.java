package com.example.spring.ai.demo.service;

import com.alibaba.cloud.ai.graph.NodeOutput;
import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.cloud.ai.graph.RunnableConfig;
import com.alibaba.cloud.ai.graph.agent.ReactAgent;
import com.example.spring.ai.demo.logging.AgentExecutionTraceLogger;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.messages.AbstractMessage;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class RagChatService {

    private static final Logger logger = LoggerFactory.getLogger(RagChatService.class);

    private final ReactAgent ragAgent;

    private final AgentExecutionTraceLogger traceLogger;

    public RagChatService(ReactAgent ragAgent, AgentExecutionTraceLogger traceLogger) {
        this.ragAgent = ragAgent;
        this.traceLogger = traceLogger;
    }

    public ChatResult chat(String message, String threadId) {
        String actualThreadId = StringUtils.hasText(threadId) ? threadId : UUID.randomUUID().toString();

        if (!StringUtils.hasText(message)) {
            return new ChatResult("Message must not be empty.", actualThreadId, false);
        }

        try {
            traceLogger.start(actualThreadId, message);
            RunnableConfig config = RunnableConfig.builder().threadId(actualThreadId).build();
            NodeOutput result = ragAgent.stream(message, config)
                    .doOnNext(output -> traceLogger.logNode(actualThreadId, output))
                    .blockLast();
            String response = extractResponse(result);

            traceLogger.finish(actualThreadId, response);
            logger.info("RAG response generated. threadId={}", actualThreadId);
            return new ChatResult(response, actualThreadId, true);
        }
        catch (Exception e) {
            traceLogger.error(actualThreadId, e);
            logger.error("Error processing RAG chat request. threadId={}", actualThreadId, e);
            return new ChatResult("Sorry, an error occurred: " + e.getMessage(), actualThreadId, false);
        }
    }

    private String extractResponse(NodeOutput result) {
        if (result == null) {
            return "No response generated.";
        }

        OverAllState state = result.state();

        Optional<Object> output = state.value("output");
        if (output.isPresent()) {
            return String.valueOf(output.get());
        }

        Optional<List<AbstractMessage>> messages = state.value("messages");
        if (messages.isPresent() && !messages.get().isEmpty()) {
            List<AbstractMessage> msgList = messages.get();
            return msgList.get(msgList.size() - 1).getText();
        }

        return state.toString();
    }

    public record ChatResult(String response, String threadId, boolean success) {
    }
}
