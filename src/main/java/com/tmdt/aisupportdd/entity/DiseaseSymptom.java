package com.tmdt.aisupportdd.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(
        name = "disease_symptom",
        uniqueConstraints = @UniqueConstraint(name = "uk_disease_symptom_pair", columnNames = {"disease_id", "symptom_id"})
)
@Getter
@Setter
public class DiseaseSymptom extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "disease_id", nullable = false)
    private Disease disease;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "symptom_id", nullable = false)
    private Symptom symptom;

    private Double weight;
}
