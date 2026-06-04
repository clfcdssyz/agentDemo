/*
 * Copyright 2026-2027 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.example.spring.ai.demo.controller;

import com.example.spring.ai.demo.service.RagChatService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

/**
 * Controller for the RAG Agent.
 */
@Controller
@RequestMapping("/api/rag")
public class RagAgentController {

    private static final Logger logger = LoggerFactory.getLogger(RagAgentController.class);

    private final RagChatService ragChatService;

    public RagAgentController(RagChatService ragChatService) {
        this.ragChatService = ragChatService;
    }

    @GetMapping("/")
    public String index() {
        return "index";
    }

    @PostMapping("/chat")
    @ResponseBody
    public ChatResponse chat(@RequestBody ChatRequest request) {
        logger.info("Received chat request: {}", request.message());

        RagChatService.ChatResult result = ragChatService.chat(request.message(), request.threadId());
        return new ChatResponse(result.response(), result.threadId(), result.success());
    }

    @GetMapping("/chat")
    @ResponseBody
    public ChatResponse chatGet(@RequestParam("message") String message,
            @RequestParam(value = "threadId", required = false) String threadId) {
        return chat(new ChatRequest(message, threadId));
    }

    public record ChatRequest(String message, String threadId) {
    }

    public record ChatResponse(String response, String threadId, boolean success) {
    }
}
