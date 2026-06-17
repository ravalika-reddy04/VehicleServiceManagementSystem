package com.vsms.dto.response;

import lombok.*;
import java.math.BigDecimal;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class ServiceTypeResponse {
    private Long id;
    private String name;
    private String description;
    private Integer estimatedDurationMinutes;
    private BigDecimal basePrice;
    private boolean active;
}
