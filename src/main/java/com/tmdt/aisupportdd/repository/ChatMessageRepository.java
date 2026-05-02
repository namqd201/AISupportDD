package com.tmdt.aisupportdd.repository;

import com.tmdt.aisupportdd.entity.ChatMessage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {

    List<ChatMessage> findBySessionIdAndIsDeletedFalseOrderByCreatedAtAsc(Long sessionId);
}
