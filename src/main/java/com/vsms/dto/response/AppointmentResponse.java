package com.vsms.dto.response;

import com.vsms.enums.AppointmentStatus;
import lombok.*;

import java.time.LocalDateTime;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class AppointmentResponse {
    private Long id;
    private Long vehicleId;
    private String vehicleInfo;
    private String customerName;
    private Long serviceTypeId;
    private String serviceTypeName;
    private LocalDateTime scheduledDateTime;
    private Integer estimatedDurationMinutes;
    private AppointmentStatus status;
    private String notes;
    private LocalDateTime createdAt;
}
