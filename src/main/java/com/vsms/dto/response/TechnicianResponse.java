package com.vsms.dto.response;

import lombok.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class TechnicianResponse {
    private Long id;
    private Long userId;
    private String fullName;
    private String email;
    private String specializations;
    private boolean available;
}
