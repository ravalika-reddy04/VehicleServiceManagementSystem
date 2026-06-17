package com.vsms.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AppointmentRequest {
    @NotNull
    private Long vehicleId;
    @NotNull
    private Long serviceTypeId;
    @NotNull
    private LocalDateTime scheduledDateTime;
    private String notes;
}
