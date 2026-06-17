package com.vsms.dto.response;

import com.vsms.enums.ServiceStatus;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class ServiceRecordResponse {
    private Long id;
    private Long vehicleId;
    private String vehicleInfo;
    private Long technicianId;
    private String technicianName;
    private Long serviceTypeId;
    private String serviceTypeName;
    private ServiceStatus status;
    private String diagnosis;
    private String resolution;
    private LocalDate scheduledDate;
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;
    private BigDecimal laborCost;
    private BigDecimal partsCost;
    private BigDecimal totalCost;
    private String notes;
    private LocalDateTime createdAt;
}
