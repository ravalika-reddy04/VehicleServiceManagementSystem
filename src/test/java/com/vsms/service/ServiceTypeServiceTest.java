package com.vsms.service;

import com.vsms.dto.request.ServiceTypeRequest;
import com.vsms.dto.response.ServiceTypeResponse;
import com.vsms.entity.ServiceType;
import com.vsms.exception.ConflictException;
import com.vsms.exception.ResourceNotFoundException;
import com.vsms.repository.ServiceTypeRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ServiceTypeServiceTest {

    @Mock private ServiceTypeRepository serviceTypeRepository;
    @InjectMocks private ServiceTypeService serviceTypeService;

    private ServiceType buildServiceType() {
        ServiceType st = new ServiceType();
        st.setId(1L); st.setName("Oil Change");
        st.setDescription("Standard oil change"); st.setEstimatedDurationMinutes(30);
        st.setBasePrice(new BigDecimal("49.99")); st.setActive(true);
        return st;
    }

    @Test
    void create_uniqueName_savesSuccessfully() {
        when(serviceTypeRepository.existsByName("Oil Change")).thenReturn(false);
        when(serviceTypeRepository.save(any())).thenReturn(buildServiceType());
        ServiceTypeRequest req = new ServiceTypeRequest("Oil Change", "Standard oil change", 30, new BigDecimal("49.99"));

        ServiceTypeResponse response = serviceTypeService.create(req);

        assertThat(response.getName()).isEqualTo("Oil Change");
        assertThat(response.getBasePrice()).isEqualByComparingTo("49.99");
    }

    @Test
    void create_duplicateName_throwsConflict() {
        when(serviceTypeRepository.existsByName("Oil Change")).thenReturn(true);
        ServiceTypeRequest req = new ServiceTypeRequest("Oil Change", "desc", 30, BigDecimal.TEN);

        assertThatThrownBy(() -> serviceTypeService.create(req))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("Oil Change");
    }

    @Test
    void getAllActive_returnsOnlyActiveTypes() {
        ServiceType inactive = buildServiceType();
        inactive.setActive(false);
        when(serviceTypeRepository.findByActiveTrue()).thenReturn(List.of(buildServiceType()));

        List<ServiceTypeResponse> result = serviceTypeService.getAllActive();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).isActive()).isTrue();
    }

    @Test
    void toggleStatus_activeTurnsFalse() {
        ServiceType st = buildServiceType();
        when(serviceTypeRepository.findById(1L)).thenReturn(Optional.of(st));

        serviceTypeService.toggleStatus(1L);

        verify(serviceTypeRepository).save(argThat(s -> !s.isActive()));
    }

    @Test
    void getById_nonExistentId_throwsNotFoundException() {
        when(serviceTypeRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> serviceTypeService.getById(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
