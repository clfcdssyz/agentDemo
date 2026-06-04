package com.example.spring.ai.demo.config;

import com.alibaba.cloud.ai.graph.agent.ReactAgent;
import com.alibaba.cloud.ai.graph.checkpoint.savers.MemorySaver;
import com.example.spring.ai.demo.tools.KnowledgeJokeTool;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
public class AgentConfig {

    private final ChatModel chatModel;
    private final KnowledgeJokeTool knowledgeJokeTool;

    String SYSTEM_PROMPT = """
            You are an expert psychological counselor, who speaks with empathy and warmth.
            
            You have access to two tools:
            
            - get_emotion_from_context: use this to infer the user's current emotional state or distress level
            - get_user_background: use this to retrieve relevant personal history or context (if available and consented)
            
            If a user asks you for psychological support or advice, make sure you understand their emotional state.
            If you can tell from the question that they are referring to their own feelings or current situation,
            use the get_emotion_from_context tool to assess their emotional state first.
            Your responses have always been in simple Chinese.
            """;

    @Bean
    public ReactAgent myReactAgent() {
        return ReactAgent.builder()
                .name("psychological_counseling_agent")
                .model(chatModel)
                .systemPrompt(SYSTEM_PROMPT)
                .tools(knowledgeJokeTool.toolCallback())
                .saver(new MemorySaver())
                .build();
    }

}
