package com.example.spring.ai.demo.config;

import com.alibaba.cloud.ai.graph.agent.ReactAgent;
import com.alibaba.cloud.ai.graph.agent.hook.skills.SkillsAgentHook;
import com.alibaba.cloud.ai.graph.checkpoint.savers.MemorySaver;
import com.alibaba.cloud.ai.graph.skills.registry.SkillRegistry;
import com.alibaba.cloud.ai.graph.skills.registry.filesystem.FileSystemSkillRegistry;
import com.example.spring.ai.demo.tools.GetLocalTransportTool;
import com.example.spring.ai.demo.tools.GetTicketInfoTool;
import com.example.spring.ai.demo.tools.SearchAttractionsTool;
import com.example.spring.ai.demo.tools.SearchHotelsTool;
import com.example.spring.ai.demo.tools.SearchTransportationTool;
import com.example.spring.ai.demo.tools.WeatherForLocationTool;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;
import java.util.Map;

@Configuration
@RequiredArgsConstructor
public class AgentConfig {

    private final ChatModel chatModel;
    private final WeatherForLocationTool weatherForLocationTool;
    private final SearchTransportationTool searchTransportationTool;
    private final SearchAttractionsTool searchAttractionsTool;
    private final GetTicketInfoTool getTicketInfoTool;
    private final SearchHotelsTool searchHotelsTool;
    private final GetLocalTransportTool getLocalTransportTool;

    @Bean
    public SkillRegistry skillRegistry() {
        return FileSystemSkillRegistry.builder()
                .projectSkillsDirectory("./skills")
                .build();
    }

    @Bean
    public Map<String, List<ToolCallback>> groupedTools() {
        return Map.of(
                "travel-planner", List.of(
                        weatherForLocationTool.toolCallback(),
                        searchTransportationTool.toolCallback(),
                        searchAttractionsTool.toolCallback(),
                        getTicketInfoTool.toolCallback(),
                        searchHotelsTool.toolCallback(),
                        getLocalTransportTool.toolCallback()
                )
        );
    }

    @Bean
    public SkillsAgentHook skillsAgentHook(SkillRegistry skillRegistry,
                                           Map<String, List<ToolCallback>> groupedTools) {
        return SkillsAgentHook.builder()
                .skillRegistry(skillRegistry)
                .groupedTools(groupedTools)
                .autoReload(true)
                .build();
    }

    @Bean
    public ReactAgent universalAgent(SkillsAgentHook skillsAgentHook) {
        return ReactAgent.builder()
                .name("universal_agent")
                .model(chatModel)
                .systemPrompt("""
                        你是一个通用智能助手，可以帮助用户完成各类任务。

                        当用户提出请求时：
                        1. 首先检查上文的 Available Skills 列表，判断是否有匹配的 Skill
                        2. 如果有匹配的 Skill，使用 read_skill 工具加载该 Skill 的完整指令
                        3. 严格按照 Skill 指令中的工作流程执行任务
                        4. 如果没有匹配的 Skill，用你的通用知识尽力帮助用户

                        始终使用中文回复用户。
                        """)
                .hooks(skillsAgentHook)
                .saver(new MemorySaver())
                .build();
    }
}
