package com.tmdt.aisupportdd.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Entity
@Table(name = "symptoms")
@Getter
@Setter
public class Symptom extends BaseEntity {

    @Column(nullable = false)
    private String name;

    @Column(name = "normalized_name")
    private String normalizedName;

    @Column(columnDefinition = "TEXT")
    private String description;

    @OneToMany(mappedBy = "symptom")
    private List<DiseaseSymptom> diseaseSymptoms;
}