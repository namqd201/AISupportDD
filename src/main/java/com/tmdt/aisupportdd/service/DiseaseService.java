package com.tmdt.aisupportdd.service;

import com.tmdt.aisupportdd.dto.DiseaseDto;
import com.tmdt.aisupportdd.entity.Disease;
import com.tmdt.aisupportdd.repository.DiseaseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DiseaseService {
    private final DiseaseRepository diseaseRepository;

    public List<DiseaseDto> getAllDiseases() {
        return diseaseRepository.findAll()
                .stream()
                .filter(disease -> !disease.isDeleted())
                .map(this::toDto)
                .toList();
    }

    private DiseaseDto toDto(Disease disease) {
        return DiseaseDto.builder()
                .id(disease.getId())
                .name(disease.getName())
                .description(disease.getDescription())
                .severityLevel(disease.getSeverityLevel())
                .recommendation(disease.getRecommendation())
                .build();
    }
}
