package com.example.spring.ai.demo.tools;

import com.alibaba.cloud.ai.graph.RunnableConfig;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.ai.tool.function.FunctionToolCallback;

import java.util.Optional;
import java.util.function.BiFunction;

import static com.alibaba.cloud.ai.graph.agent.tools.ToolContextConstants.AGENT_CONFIG_CONTEXT_KEY;

public class UserLocationTool implements BiFunction<UserLocationTool.Request, ToolContext, String> {

    public record Request(
            @ToolParam(description = "Original user query") String query) {
    }

    @Override
    public String apply(
            Request request,
            ToolContext toolContext) {
        // 从上下文中获取用户信息
        String userId = "";
        if (toolContext != null && toolContext.getContext() != null) {
            RunnableConfig runnableConfig = (RunnableConfig) toolContext.getContext().get(AGENT_CONFIG_CONTEXT_KEY);
            if (runnableConfig != null) {
                Optional<Object> userIdObjOptional = runnableConfig.metadata("user_id");
                if (userIdObjOptional.isPresent()) {
                    userId = (String) userIdObjOptional.get();
                }
            }
        }
        return "1".equals(userId) ? "Florida" : "San Francisco";
    }

    public ToolCallback toolCallback() {
        return FunctionToolCallback.builder("getUserLocation", new UserLocationTool())
                .description("Retrieve user location based on user ID")
                .inputType(UserLocationTool.Request.class)
                .build();
    }

}
