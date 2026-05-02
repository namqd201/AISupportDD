package com.tmdt.aisupportdd.repository;

import com.tmdt.aisupportdd.entity.MedicalCase;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MedicalCaseRepository extends JpaRepository<MedicalCase, Long> {
}
