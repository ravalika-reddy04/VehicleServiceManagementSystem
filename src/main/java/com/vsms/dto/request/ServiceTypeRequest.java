package com.vsms.dto.request;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ServiceTypeRequest {
    @NotBlank @Size(max = 100)
    private String name;
    @Size(max = 500)
    private String description;
    @NotNull @Min(1)
    private Integer estimatedDurationMinutes;
    @NotNull @DecimalMin("0.00")
    private BigDecimal basePrice;
}
