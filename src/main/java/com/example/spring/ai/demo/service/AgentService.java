package com.example.spring.ai.demo.service;

import com.alibaba.cloud.ai.graph.NodeOutput;
import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.cloud.ai.graph.RunnableConfig;
import com.alibaba.cloud.ai.graph.agent.ReactAgent;
import com.alibaba.cloud.ai.graph.exception.GraphRunnerException;
import com.example.spring.ai.demo.logging.AgentExecutionTraceLogger;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.messages.AbstractMessage;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AgentService {

    private final ReactAgent universalAgent;

    private final AgentExecutionTraceLogger traceLogger;

    public String chat(String userMessage) throws GraphRunnerException {
        String threadId = UUID.randomUUID().toString();
        traceLogger.start(threadId, userMessage);

        try {
            RunnableConfig config = RunnableConfig.builder().threadId(threadId).build();
            NodeOutput result = universalAgent.stream(userMessage, config)
                    .doOnNext(output -> traceLogger.logNode(threadId, output))
                    .blockLast();

            String response = extractResponse(result);
            traceLogger.finish(threadId, response);
            return response;
        }
        catch (GraphRunnerException e) {
            traceLogger.error(threadId, e);
            throw e;
        }
        catch (RuntimeException e) {
            traceLogger.error(threadId, e);
            throw e;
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

}
