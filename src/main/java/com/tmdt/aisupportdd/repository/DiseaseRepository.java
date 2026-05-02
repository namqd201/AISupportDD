package com.tmdt.aisupportdd.repository;

import com.tmdt.aisupportdd.entity.Disease;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface DiseaseRepository extends JpaRepository<Disease, Long> {

    @Query("""
            SELECT DISTINCT d FROM Disease d
            JOIN d.diseaseSymptoms ds
            WHERE d.isDeleted = false
              AND ds.isDeleted = false
            ORDER BY d.name
            """)
    List<Disease> findAllWithSymptoms();
}
