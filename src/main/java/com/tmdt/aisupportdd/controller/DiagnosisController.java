package com.tmdt.aisupportdd.controller;

import com.tmdt.aisupportdd.dto.DiagnoseRequest;
import com.tmdt.aisupportdd.dto.DiagnoseResponse;
import com.tmdt.aisupportdd.service.DiagnosisService;
import com.tmdt.aisupportdd.util.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/diagnosis")
@RequiredArgsConstructor
@Tag(name = "Diagnosis", description = "Diagnosis prediction APIs")
public class DiagnosisController {
    private final DiagnosisService diagnosisService;

    @PostMapping("/predict")
    @Operation(summary = "Predict diseases from symptoms")
    public DiagnoseResponse predict(@Valid @RequestBody DiagnoseRequest request, HttpServletRequest httpRequest) {
        // Lấy userId từ JWT token, override giá trị trong body nếu có
        Long userId = SecurityUtils.getCurrentUserId(httpRequest);
        if (userId != null) {
            request.setUserId(userId);
        }
        return diagnosisService.predict(request);
    }
}
