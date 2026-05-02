package com.tmdt.aisupportdd.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class PredictionDto {
    private Long diseaseId;
    private String diseaseName;
    private Double rawScore;
    private Double confidence;
    private String recommendation;
}
