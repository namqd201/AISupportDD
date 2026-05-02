package com.tmdt.aisupportdd.controller;

import com.tmdt.aisupportdd.dto.*;
import com.tmdt.aisupportdd.entity.ChatSession;
import com.tmdt.aisupportdd.service.ChatHistoryService;
import com.tmdt.aisupportdd.service.ChatService;
import com.tmdt.aisupportdd.service.DiagnosisService;
import com.tmdt.aisupportdd.util.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/chat")
@RequiredArgsConstructor
@Tag(name = "Chat", description = "Chat with AI health assistant")
@Slf4j
public class ChatController {

    private final ChatService chatService;
    private final ChatHistoryService chatHistoryService;
    private final DiagnosisService diagnosisService;

    @PostMapping("/message")
    @Operation(summary = "Send a message to AI health assistant")
    public ChatResponse sendMessage(@RequestBody ChatRequest request, HttpServletRequest httpRequest) {
        // Lấy userId từ JWT token, không phụ thuộc vào request body
        Long userId = SecurityUtils.getCurrentUserId(httpRequest);

        ChatSession session = chatHistoryService.getOrCreateSession(
                request.getSessionId(),
                userId,
                request.getMessage()
        );

        try {
            List<Map<String, String>> history = chatHistoryService.getConversationHistory(session.getId());

            String aiResponse = chatService.chat(request.getMessage(), history);

            chatHistoryService.saveMessage(session, "user", request.getMessage(), null);

            StringBuilder conversationText = new StringBuilder();
            for (Map<String, String> msg : history) {
                conversationText.append(msg.get("role")).append(": ").append(msg.get("content")).append("\n");
            }
            conversationText.append("user: ").append(request.getMessage()).append("\n");
            conversationText.append("assistant: ").append(aiResponse).append("\n");

            String extractedSymptoms = chatService.extractSymptomsFromConversation(conversationText.toString());
            log.info("Extracted symptoms: {}", extractedSymptoms);

            chatHistoryService.saveMessage(session, "assistant", aiResponse, extractedSymptoms);

            List<PredictionDto> suggestedDiseases = new ArrayList<>();
            if (extractedSymptoms != null && !extractedSymptoms.equals("[]") && !extractedSymptoms.isBlank()) {
                try {
                    DiagnoseRequest diagnoseRequest = new DiagnoseRequest();
                    diagnoseRequest.setInputText(conversationText.toString());
                    diagnoseRequest.setUserId(userId);
                    suggestedDiseases = diagnosisService.predict(diagnoseRequest).getPredictions();
                } catch (Exception ex) {
                    log.warn("Could not predict diseases from conversation", ex);
                }
            }

            return ChatResponse.builder()
                    .sessionId(session.getId())
                    .message(aiResponse)
                    .suggestedDiseases(suggestedDiseases)
                    .extractedSymptoms(extractedSymptoms)
                    .build();

        } catch (Exception ex) {
            log.error("Error in chat endpoint", ex);
            return ChatResponse.builder()
                    .sessionId(session.getId())
                    .message("Xin lỗi, tôi gặp lỗi kỹ thuật. Vui lòng thử lại sau.")
                    .suggestedDiseases(new ArrayList<>())
                    .extractedSymptoms("[]")
                    .build();
        }
    }

    @GetMapping("/sessions")
    @Operation(summary = "Get all chat sessions for sidebar")
    public List<ChatSessionDto> getSessions(HttpServletRequest httpRequest) {
        Long userId = SecurityUtils.getCurrentUserId(httpRequest);
        return chatHistoryService.getSessions(userId);
    }

    @GetMapping("/sessions/{sessionId}")
    @Operation(summary = "Get session detail with all messages")
    public ChatSessionDetailDto getSessionDetail(@PathVariable Long sessionId, HttpServletRequest httpRequest) {
        Long userId = SecurityUtils.getCurrentUserId(httpRequest);
        return chatHistoryService.getSessionDetail(sessionId, userId);
    }

    @DeleteMapping("/sessions/{sessionId}")
    @Operation(summary = "Delete a chat session")
    public void deleteSession(@PathVariable Long sessionId, HttpServletRequest httpRequest) {
        Long userId = SecurityUtils.getCurrentUserId(httpRequest);
        chatHistoryService.deleteSession(sessionId, userId);
    }
}
