package com.tmdt.aisupportdd.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(
        name = "case_symptoms",
        uniqueConstraints = @UniqueConstraint(name = "uk_case_symptom_pair", columnNames = {"case_id", "symptom_id"})
)
@Getter
@Setter
public class CaseSymptom extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "case_id", nullable = false)
    private MedicalCase medicalCase;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "symptom_id", nullable = false)
    private Symptom symptom;
}
