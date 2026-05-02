package com.tmdt.aisupportdd.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(
        name = "symptom_synonyms",
        uniqueConstraints = @UniqueConstraint(name = "uk_symptom_synonym_text", columnNames = {"symptom_id", "synonym"})
)
@Getter
@Setter
public class SymptomSynonym extends BaseEntity {

    @Column(nullable = false)
    private String synonym;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "symptom_id", nullable = false)
    private Symptom symptom;
}
