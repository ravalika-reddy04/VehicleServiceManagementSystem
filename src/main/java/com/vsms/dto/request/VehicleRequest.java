package com.vsms.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class VehicleRequest {
    @NotNull
    private Long customerId;
    @NotBlank @Size(max = 100)
    private String make;
    @NotBlank @Size(max = 100)
    private String model;
    @NotNull @Min(1886) @Max(2100)
    private Integer year;
    @Size(min = 17, max = 17, message = "VIN must be exactly 17 characters")
    private String vin;
    @Size(max = 20)
    private String licensePlate;
    @Size(max = 50)
    private String color;
    @Min(0)
    private Integer mileage;
}
