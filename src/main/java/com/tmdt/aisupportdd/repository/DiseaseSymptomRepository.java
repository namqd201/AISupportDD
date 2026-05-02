package com.tmdt.aisupportdd.repository;

import com.tmdt.aisupportdd.entity.DiseaseSymptom;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface DiseaseSymptomRepository extends JpaRepository<DiseaseSymptom, Long> {
    List<DiseaseSymptom> findBySymptomIdIn(Collection<Long> symptomIds);
}
