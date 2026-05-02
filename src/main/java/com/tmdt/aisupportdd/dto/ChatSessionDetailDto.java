package com.tmdt.aisupportdd.dto;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Builder
public class ChatSessionDetailDto {
    private Long id;
    private String title;
    private LocalDateTime createdAt;
    private List<ChatMessageDto> messages;
}
