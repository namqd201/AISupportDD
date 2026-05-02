package com.tmdt.aisupportdd.repository;

import com.tmdt.aisupportdd.entity.Symptom;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface SymptomRepository extends JpaRepository<Symptom, Long> {
    @Query("""
            select s from Symptom s
            where lower(s.normalizedName) in :normalizedNames
               or lower(s.name) in :normalizedNames
            """)
    List<Symptom> findMatchedSymptoms(@Param("normalizedNames") Collection<String> normalizedNames);
}
