package com.vsms.repository;

import com.vsms.entity.ServiceRecord;
import com.vsms.enums.ServiceStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ServiceRecordRepository extends JpaRepository<ServiceRecord, Long> {
    Page<ServiceRecord> findByVehicleId(Long vehicleId, Pageable pageable);
    Page<ServiceRecord> findByTechnicianId(Long technicianId, Pageable pageable);
    Page<ServiceRecord> findByStatus(ServiceStatus status, Pageable pageable);
    List<ServiceRecord> findByVehicleIdOrderByCreatedAtDesc(Long vehicleId);
}
