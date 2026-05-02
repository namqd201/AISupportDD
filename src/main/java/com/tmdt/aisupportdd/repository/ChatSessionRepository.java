package com.tmdt.aisupportdd.repository;

import com.tmdt.aisupportdd.entity.ChatSession;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ChatSessionRepository extends JpaRepository<ChatSession, Long> {

    List<ChatSession> findByUserIdAndIsDeletedFalseOrderByCreatedAtDesc(Long userId);

    List<ChatSession> findByUserIsNullAndIsDeletedFalseOrderByCreatedAtDesc();
}
