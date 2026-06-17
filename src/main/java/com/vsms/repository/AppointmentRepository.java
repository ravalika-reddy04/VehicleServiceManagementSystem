package com.vsms.repository;

import com.vsms.entity.Appointment;
import com.vsms.enums.AppointmentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    Page<Appointment> findByVehicleCustomerId(Long customerId, Pageable pageable);
    Page<Appointment> findByVehicleId(Long vehicleId, Pageable pageable);
    Page<Appointment> findByStatus(AppointmentStatus status, Pageable pageable);

    @Query("SELECT a FROM Appointment a WHERE " +
           "a.status NOT IN (com.vsms.enums.AppointmentStatus.CANCELLED, " +
           "com.vsms.enums.AppointmentStatus.COMPLETED, " +
           "com.vsms.enums.AppointmentStatus.NO_SHOW) " +
           "AND a.scheduledDateTime < :end " +
           "AND timestampadd(MINUTE, a.estimatedDurationMinutes, a.scheduledDateTime) > :start")
    List<Appointment> findConflicting(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
}
