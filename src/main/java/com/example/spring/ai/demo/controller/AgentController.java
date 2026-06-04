package com.example.spring.ai.demo.controller;

import com.alibaba.cloud.ai.graph.exception.GraphRunnerException;
import com.example.spring.ai.demo.service.AgentService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/agent")
public class AgentController {

    private final AgentService agentService;

    @GetMapping("/chat")
    public String chat(@RequestParam String message) throws GraphRunnerException {
        return agentService.chat(message);
    }

}
