package com.tmdt.aisupportdd.controller;

import com.tmdt.aisupportdd.dto.DiseaseDto;
import com.tmdt.aisupportdd.service.DiseaseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/diseases")
@RequiredArgsConstructor
@Tag(name = "Disease", description = "Disease catalog APIs")
public class DiseaseController {
    private final DiseaseService diseaseService;

    @GetMapping
    @Operation(summary = "Get all diseases")
    public List<DiseaseDto> getAllDiseases() {
        return diseaseService.getAllDiseases();
    }
}
