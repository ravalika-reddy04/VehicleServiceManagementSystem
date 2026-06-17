package com.vsms.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
public class ServiceRecordRequest {
    @NotNull
    private Long vehicleId;
    @NotNull
    private Long serviceTypeId;
    @NotNull
    private LocalDate scheduledDate;
    private Long technicianId;
    private String diagnosis;
    private String notes;
}
