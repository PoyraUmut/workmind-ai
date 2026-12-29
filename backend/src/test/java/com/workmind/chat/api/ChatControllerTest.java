package com.workmind.chat.api;

import com.workmind.chat.application.ChatService;
import com.workmind.identity.config.SecurityConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.mockito.BDDMockito.given;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ChatController.class)
@AutoConfigureMockMvc
@Import(SecurityConfiguration.class)
class ChatControllerTest {

    private static final UUID ORGANIZATION_ID = UUID.fromString("8cb28f20-6a7f-4b2c-bfc9-3bb40acfc85c");
    private static final UUID USER_ID = UUID.fromString("b5cb31b8-9e7e-49d0-90a0-650d5d1d7d21"); 
    private static final UUID CONVERSATION_ID = UUID.fromString("1d7d839d-b6cc-4a64-8f4a-6c7602cb14df");

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ChatService chatService;

    @Test
    void returnsAnswerForAuthenticatedOrganization() throws Exception {
        given(chatService.reply("Hello", ORGANIZATION_ID, USER_ID, null))
                .willReturn(new ChatResponse(CONVERSATION_ID, "Hello. How can I help?", List.of()));

        mockMvc.perform(post("/api/v1/chat")
                        .with(jwt().jwt(token -> token
                                .claim("organization_id", ORGANIZATION_ID.toString())
                                .claim("user_id", USER_ID.toString())))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"message\":\"Hello\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.conversationId").value(CONVERSATION_ID.toString()))
                .andExpect(jsonPath("$.answer").value("Hello. How can I help?"))
                .andExpect(jsonPath("$.citations").isArray());
    }

    @Test
    void acceptsAnExistingConversationId() throws Exception {
        given(chatService.reply("Follow up", ORGANIZATION_ID, USER_ID, CONVERSATION_ID))
                .willReturn(new ChatResponse(CONVERSATION_ID, "Follow-up answer", List.of()));

        mockMvc.perform(post("/api/v1/chat")
                        .with(jwt().jwt(token -> token
                                .claim("organization_id", ORGANIZATION_ID.toString())
                                .claim("user_id", USER_ID.toString())))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"message\":\"Follow up\",\"conversationId\":\"" + CONVERSATION_ID + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.conversationId").value(CONVERSATION_ID.toString()));
    }

    @Test
    void rejectsUnauthenticatedRequests() throws Exception {
        mockMvc.perform(post("/api/v1/chat")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"message\":\"Hello\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void rejectsBlankMessage() throws Exception {
        mockMvc.perform(post("/api/v1/chat")
                        .with(jwt().jwt(token -> token
                                .claim("organization_id", ORGANIZATION_ID.toString())
                                .claim("user_id", USER_ID.toString())))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"message\":\"   \"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
    }

    @Test
    void rejectsMessageLongerThanLimit() throws Exception {
        String message = "a".repeat(4001);
        mockMvc.perform(post("/api/v1/chat")
                        .with(jwt().jwt(token -> token
                                .claim("organization_id", ORGANIZATION_ID.toString())
                                .claim("user_id", USER_ID.toString())))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"message\":\"" + message + "\"}"))
                .andExpect(status().isBadRequest());
    }
}
