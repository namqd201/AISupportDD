package com.tmdt.aisupportdd.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(
        name = "embeddings",
        uniqueConstraints = @UniqueConstraint(name = "uk_embedding_entity", columnNames = {"entity_type", "entity_id"})
)
@Getter
@Setter
public class Embedding extends BaseEntity {

    @Enumerated(EnumType.STRING)
    @Column(name = "entity_type", nullable = false, length = 32)
    private EmbeddingEntityType entityType;

    @Column(name = "entity_id", nullable = false)
    private Long entityId;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String vector;
}
