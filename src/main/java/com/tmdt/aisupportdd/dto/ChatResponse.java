package com.tmdt.aisupportdd.dto;

import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
public class ChatResponse {
    private Long sessionId;
    private String message;
    private List<PredictionDto> suggestedDiseases;
    private String extractedSymptoms;
}
