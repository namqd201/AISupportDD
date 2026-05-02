package com.tmdt.aisupportdd.dto;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Builder
public class ChatMessageDto {
    private Long id;
    private String role;
    private String content;
    private String extractedSymptoms;
    private List<PredictionDto> suggestedDiseases;
    private LocalDateTime createdAt;
}
