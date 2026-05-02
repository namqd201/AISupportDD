package com.tmdt.aisupportdd.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Entity
@Table(name = "medical_cases")
@Getter
@Setter
public class MedicalCase extends BaseEntity {

    @Column(columnDefinition = "TEXT")
    private String inputText;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @OneToMany(mappedBy = "medicalCase")
    private List<CaseSymptom> caseSymptoms;

    @OneToMany(mappedBy = "medicalCase")
    private List<CasePrediction> predictions;
}
