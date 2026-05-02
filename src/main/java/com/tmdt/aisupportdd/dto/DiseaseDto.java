package com.tmdt.aisupportdd.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class DiseaseDto {
    private Long id;
    private String name;
    private String description;
    private Integer severityLevel;
    private String recommendation;
}
