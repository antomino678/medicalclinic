package com.antomino678.medicalclinic.repository;

import com.antomino678.medicalclinic.model.Patient;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PatientRepository extends JpaRepository<Patient, Long> {
    @EntityGraph(attributePaths = "user")
    Page<Patient> findAll(Pageable pageable);

    Optional<Patient> findByUserEmail(String email);

    boolean existsByUserId(Long userId);

    boolean existsByUserEmail(String email);
}
