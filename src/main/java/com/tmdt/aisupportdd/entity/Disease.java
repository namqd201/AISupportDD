package com.tmdt.aisupportdd.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Entity
@Table(name = "diseases")
@Getter
@Setter
public class Disease extends BaseEntity {

    @Column(nullable = false)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "severity_level")
    private Integer severityLevel;

    @Column(columnDefinition = "TEXT")
    private String recommendation;

    @OneToMany(mappedBy = "disease")
    private List<DiseaseSymptom> diseaseSymptoms;
}