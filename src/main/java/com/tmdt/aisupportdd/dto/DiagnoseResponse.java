package com.tmdt.aisupportdd.dto;

import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
public class DiagnoseResponse {
    private Long medicalCaseId;
    private String model;
    private List<String> matchedSymptoms;
    private List<PredictionDto> predictions;
}
