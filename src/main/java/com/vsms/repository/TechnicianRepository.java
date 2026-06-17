package com.vsms.repository;

import com.vsms.entity.Technician;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TechnicianRepository extends JpaRepository<Technician, Long> {
    List<Technician> findByAvailableTrue();
    Optional<Technician> findByUserId(Long userId);
}
