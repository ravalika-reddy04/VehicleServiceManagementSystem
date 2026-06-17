package com.vsms.dto.response;

import lombok.*;
import java.time.LocalDateTime;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class VehicleResponse {
    private Long id;
    private Long customerId;
    private String customerName;
    private String make;
    private String model;
    private Integer year;
    private String vin;
    private String licensePlate;
    private String color;
    private Integer mileage;
    private LocalDateTime createdAt;
}
