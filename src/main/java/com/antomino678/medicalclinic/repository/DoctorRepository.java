package com.antomino678.medicalclinic.repository;

import com.antomino678.medicalclinic.model.Doctor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DoctorRepository extends JpaRepository<Doctor, Long> {
    @EntityGraph(attributePaths = "user")
    Page<Doctor> findAll(Pageable pageable);

    boolean existsByUserId(Long userId);

}
