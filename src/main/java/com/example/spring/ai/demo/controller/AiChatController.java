package com.example.spring.ai.demo.controller;

import java.time.Instant;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ai")
public class AiChatController {

	private final ChatClient chatClient;

	public AiChatController(ChatClient.Builder chatClientBuilder) {
		this.chatClient = chatClientBuilder.build();
	}

	@GetMapping("/chat")
	public AiChatResponse chat(@RequestParam(defaultValue = "Hello, please introduce yourself.") String message) {
		return callModel(message);
	}

	@PostMapping("/chat")
	public AiChatResponse chat(@RequestBody AiChatRequest request) {
		return callModel(request.message());
	}

	private AiChatResponse callModel(String message) {
		String prompt = StringUtils.hasText(message) ? message : "Hello, please introduce yourself.";
		String content = chatClient.prompt()
				.user(prompt)
				.call()
				.content();
		return new AiChatResponse(prompt, content, Instant.now());
	}

	public record AiChatRequest(String message) {
	}

	public record AiChatResponse(String prompt, String answer, Instant createdAt) {
	}
}
