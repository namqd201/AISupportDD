package com.tmdt.aisupportdd.service;

import com.tmdt.aisupportdd.dto.ChatMessageDto;
import com.tmdt.aisupportdd.dto.ChatSessionDetailDto;
import com.tmdt.aisupportdd.dto.ChatSessionDto;
import com.tmdt.aisupportdd.entity.ChatMessage;
import com.tmdt.aisupportdd.entity.ChatSession;
import com.tmdt.aisupportdd.entity.User;
import com.tmdt.aisupportdd.repository.ChatMessageRepository;
import com.tmdt.aisupportdd.repository.ChatSessionRepository;
import com.tmdt.aisupportdd.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ChatHistoryService {

    private final ChatSessionRepository chatSessionRepository;
    private final ChatMessageRepository chatMessageRepository;
    private final UserRepository userRepository;

    // Lấy danh sách session của user (hiển thị sidebar)
    public List<ChatSessionDto> getSessions(Long userId) {
        List<ChatSession> sessions = userId != null
                ? chatSessionRepository.findByUserIdAndIsDeletedFalseOrderByCreatedAtDesc(userId)
                : chatSessionRepository.findByUserIsNullAndIsDeletedFalseOrderByCreatedAtDesc();

        return sessions.stream()
                .map(s -> ChatSessionDto.builder()
                        .id(s.getId())
                        .title(s.getTitle())
                        .createdAt(s.getCreatedAt())
                        .updatedAt(s.getUpdatedAt())
                        .build())
                .collect(Collectors.toList());
    }

    // Lấy chi tiết 1 session kèm toàn bộ tin nhắn — kiểm tra ownership
    public ChatSessionDetailDto getSessionDetail(Long sessionId, Long userId) {
        ChatSession session = chatSessionRepository.findById(sessionId)
                .filter(s -> !s.isDeleted())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Session not found"));

        // Kiểm tra session có thuộc về user hiện tại không
        Long sessionOwnerId = session.getUser() != null ? session.getUser().getId() : null;
        if (!java.util.Objects.equals(sessionOwnerId, userId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Access denied");
        }

        List<ChatMessage> messages = chatMessageRepository
                .findBySessionIdAndIsDeletedFalseOrderByCreatedAtAsc(sessionId);

        List<ChatMessageDto> messageDtos = messages.stream()
                .map(m -> ChatMessageDto.builder()
                        .id(m.getId())
                        .role(m.getRole())
                        .content(m.getContent())
                        .extractedSymptoms(m.getExtractedSymptoms())
                        .createdAt(m.getCreatedAt())
                        .build())
                .collect(Collectors.toList());

        return ChatSessionDetailDto.builder()
                .id(session.getId())
                .title(session.getTitle())
                .createdAt(session.getCreatedAt())
                .messages(messageDtos)
                .build();
    }

    // Tạo session mới hoặc lấy session cũ, lưu tin nhắn user + assistant
    @Transactional
    public ChatSession getOrCreateSession(Long sessionId, Long userId, String firstUserMessage) {
        if (sessionId != null) {
            return chatSessionRepository.findById(sessionId)
                    .filter(s -> !s.isDeleted())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Session not found"));
        }

        // Tạo session mới
        ChatSession session = new ChatSession();
        // Title = 50 ký tự đầu của tin nhắn đầu tiên
        String title = firstUserMessage.length() > 50
                ? firstUserMessage.substring(0, 50) + "..."
                : firstUserMessage;
        session.setTitle(title);

        if (userId != null) {
            User user = userRepository.findById(userId).orElse(null);
            session.setUser(user);
        }

        return chatSessionRepository.save(session);
    }

    @Transactional
    public void saveMessage(ChatSession session, String role, String content, String extractedSymptoms) {
        ChatMessage message = new ChatMessage();
        message.setSession(session);
        message.setRole(role);
        message.setContent(content);
        message.setExtractedSymptoms(extractedSymptoms);
        chatMessageRepository.save(message);
    }

    // Lấy lịch sử tin nhắn của session để truyền vào AI
    public List<Map<String, String>> getConversationHistory(Long sessionId) {
        if (sessionId == null) return List.of();

        return chatMessageRepository
                .findBySessionIdAndIsDeletedFalseOrderByCreatedAtAsc(sessionId)
                .stream()
                .map(m -> Map.of("role", m.getRole(), "content", m.getContent()))
                .collect(Collectors.toList());
    }

    // Xóa mềm session — kiểm tra ownership
    @Transactional
    public void deleteSession(Long sessionId, Long userId) {
        ChatSession session = chatSessionRepository.findById(sessionId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Session not found"));

        Long sessionOwnerId = session.getUser() != null ? session.getUser().getId() : null;
        if (!java.util.Objects.equals(sessionOwnerId, userId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Access denied");
        }

        session.setDeleted(true);
        chatSessionRepository.save(session);
    }
}
