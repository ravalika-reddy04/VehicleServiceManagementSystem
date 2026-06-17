package com.vsms.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.vsms.dto.request.CustomerRequest;
import com.vsms.dto.response.CustomerResponse;
import com.vsms.dto.response.PagedResponse;
import com.vsms.security.JwtTokenProvider;
import com.vsms.security.UserDetailsServiceImpl;
import com.vsms.service.CustomerService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CustomerController.class)
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
class CustomerControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;

    @MockBean private CustomerService customerService;
    @MockBean private JwtTokenProvider jwtTokenProvider;
    @MockBean private UserDetailsServiceImpl userDetailsService;

    private CustomerResponse mockCustomer() {
        return CustomerResponse.builder()
                .id(1L).firstName("John").lastName("Smith")
                .email("john@example.com").phone("+1-555-001")
                .vehicleCount(2).createdAt(LocalDateTime.now())
                .build();
    }

    @Test
    void getAll_returnsPagedList() throws Exception {
        PagedResponse<CustomerResponse> paged = PagedResponse.<CustomerResponse>builder()
                .content(List.of(mockCustomer())).page(0).size(20)
                .totalElements(1).totalPages(1).last(true).build();
        when(customerService.getAll(isNull(), eq(0), eq(20))).thenReturn(paged);

        mockMvc.perform(get("/api/customers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].firstName").value("John"))
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    void getById_existingId_returnsCustomer() throws Exception {
        when(customerService.getById(1L)).thenReturn(mockCustomer());

        mockMvc.perform(get("/api/customers/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("john@example.com"));
    }

    @Test
    void create_validRequest_returns201() throws Exception {
        when(customerService.create(any())).thenReturn(mockCustomer());
        CustomerRequest req = new CustomerRequest("John", "Smith", "john@example.com", "+1-555-001", "123 Main St");

        mockMvc.perform(post("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void create_missingFirstName_returns400() throws Exception {
        CustomerRequest req = new CustomerRequest("", "Smith", "john@example.com", "+1-555-001", null);

        mockMvc.perform(post("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest());
    }
}
