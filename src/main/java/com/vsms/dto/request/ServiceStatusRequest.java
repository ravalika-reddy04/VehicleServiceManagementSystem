package com.vsms.dto.request;

import com.vsms.enums.ServiceStatus;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ServiceStatusRequest {
    @NotNull
    private ServiceStatus status;
    private String notes;
    private String resolution;
}
