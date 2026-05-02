package com.tmdt.aisupportdd.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class DiagnoseRequest {
    private Long userId;
    private String inputText;
    private List<String> symptomNames;
}
