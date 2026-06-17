package com.vsms.service;

import com.vsms.dto.request.CustomerRequest;
import com.vsms.dto.response.CustomerResponse;
import com.vsms.entity.Customer;
import com.vsms.exception.ConflictException;
import com.vsms.exception.ResourceNotFoundException;
import com.vsms.repository.CustomerRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

    @Mock private CustomerRepository customerRepository;
    @InjectMocks private CustomerService customerService;

    private Customer buildCustomer() {
        Customer c = new Customer();
        c.setId(1L);
        c.setFirstName("Jane"); c.setLastName("Doe");
        c.setEmail("jane@example.com"); c.setPhone("+1-555-100");
        c.setVehicles(new ArrayList<>());
        return c;
    }

    @Test
    void create_newEmail_savesAndReturnsResponse() {
        CustomerRequest req = new CustomerRequest("Jane", "Doe", "jane@example.com", "+1-555-100", null);
        when(customerRepository.existsByEmail("jane@example.com")).thenReturn(false);
        when(customerRepository.save(any())).thenReturn(buildCustomer());

        CustomerResponse response = customerService.create(req);

        assertThat(response.getEmail()).isEqualTo("jane@example.com");
        assertThat(response.getFirstName()).isEqualTo("Jane");
        verify(customerRepository).save(any());
    }

    @Test
    void create_duplicateEmail_throwsConflictException() {
        CustomerRequest req = new CustomerRequest("Jane", "Doe", "jane@example.com", "+1-555-100", null);
        when(customerRepository.existsByEmail("jane@example.com")).thenReturn(true);

        assertThatThrownBy(() -> customerService.create(req))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("jane@example.com");
    }

    @Test
    void getById_existingId_returnsCustomer() {
        when(customerRepository.findById(1L)).thenReturn(Optional.of(buildCustomer()));

        CustomerResponse response = customerService.getById(1L);

        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getVehicleCount()).isEqualTo(0);
    }

    @Test
    void getById_nonExistentId_throwsResourceNotFoundException() {
        when(customerRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> customerService.getById(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void delete_existingCustomer_callsRepositoryDelete() {
        when(customerRepository.findById(1L)).thenReturn(Optional.of(buildCustomer()));

        customerService.delete(1L);

        verify(customerRepository).delete(any(Customer.class));
    }
}
