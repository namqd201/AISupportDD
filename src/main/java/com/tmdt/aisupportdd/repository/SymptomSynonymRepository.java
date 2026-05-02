package com.tmdt.aisupportdd.repository;

import com.tmdt.aisupportdd.entity.SymptomSynonym;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SymptomSynonymRepository extends JpaRepository<SymptomSynonym, Long> {
    List<SymptomSynonym> findByIsDeletedFalse();
}
