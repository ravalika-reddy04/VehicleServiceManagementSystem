package com.vsms.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CustomerRequest {
    @NotBlank @Size(min = 2, max = 100)
    private String firstName;
    @NotBlank @Size(min = 2, max = 100)
    private String lastName;
    @NotBlank @Email
    private String email;
    @Size(max = 20)
    private String phone;
    @Size(max = 255)
    private String address;
}
