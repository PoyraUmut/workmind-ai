package com.workmind.chat.application;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class ChatService {

    private static final String SYSTEM_PROMPT = """
            You are WorkMind AI, a concise and helpful company knowledge assistant.
            Answer clearly and do not claim access to company documents or systems unless
            their content is explicitly provided in the conversation.
            If the available information is insufficient, say so.
            """;

    private final ChatClient chatClient;

    public ChatService(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder.build();
    }

    public String reply(String message) {
        String answer = chatClient.prompt()
                .system(SYSTEM_PROMPT)
                .user(message)
                .call()
                .content();

        if (answer == null || answer.isBlank()) {
            throw new IllegalStateException("The AI provider returned an empty response");
        }

        return answer;
    }
}
