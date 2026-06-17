package com.vsms.service;

import com.vsms.dto.request.ServiceStatusRequest;
import com.vsms.dto.response.ServiceRecordResponse;
import com.vsms.entity.*;
import com.vsms.enums.ServiceStatus;
import com.vsms.exception.BadRequestException;
import com.vsms.repository.ServiceRecordRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ServiceRecordServiceTest {

    @Mock private ServiceRecordRepository serviceRecordRepository;
    @Mock private VehicleService vehicleService;
    @Mock private ServiceTypeService serviceTypeService;
    @Mock private TechnicianService technicianService;
    @InjectMocks private ServiceRecordService serviceRecordService;

    private ServiceRecord buildRecord(ServiceStatus status) {
        Customer customer = new Customer();
        customer.setId(1L); customer.setFirstName("John"); customer.setLastName("Doe");
        customer.setVehicles(new ArrayList<>());

        Vehicle vehicle = new Vehicle();
        vehicle.setId(1L); vehicle.setCustomer(customer);
        vehicle.setMake("Honda"); vehicle.setModel("Civic"); vehicle.setYear(2019);

        ServiceType serviceType = new ServiceType();
        serviceType.setId(1L); serviceType.setName("Oil Change");
        serviceType.setEstimatedDurationMinutes(30); serviceType.setActive(true);
        serviceType.setBasePrice(new BigDecimal("49.99"));

        ServiceRecord record = new ServiceRecord();
        record.setId(1L); record.setVehicle(vehicle); record.setServiceType(serviceType);
        record.setScheduledDate(LocalDate.now().plusDays(1)); record.setStatus(status);
        record.setLaborCost(BigDecimal.ZERO); record.setPartsCost(BigDecimal.ZERO);
        record.setTotalCost(BigDecimal.ZERO); record.setServiceItems(new ArrayList<>());
        return record;
    }

    @Test
    void updateStatus_scheduledToInProgress_setsStartedAt() {
        ServiceRecord record = buildRecord(ServiceStatus.SCHEDULED);
        when(serviceRecordRepository.findById(1L)).thenReturn(Optional.of(record));
        when(serviceRecordRepository.save(any())).thenReturn(record);
        ServiceStatusRequest req = new ServiceStatusRequest(ServiceStatus.IN_PROGRESS, null, null);

        serviceRecordService.updateStatus(1L, req);

        verify(serviceRecordRepository).save(argThat(r -> r.getStartedAt() != null));
    }

    @Test
    void updateStatus_inProgressToCompleted_setsCompletedAt() {
        ServiceRecord record = buildRecord(ServiceStatus.IN_PROGRESS);
        when(serviceRecordRepository.findById(1L)).thenReturn(Optional.of(record));
        when(serviceRecordRepository.save(any())).thenReturn(record);
        ServiceStatusRequest req = new ServiceStatusRequest(ServiceStatus.COMPLETED, null, "Done");

        serviceRecordService.updateStatus(1L, req);

        verify(serviceRecordRepository).save(argThat(r -> r.getCompletedAt() != null));
    }

    @Test
    void updateStatus_completedRecord_throwsBadRequest() {
        ServiceRecord record = buildRecord(ServiceStatus.COMPLETED);
        when(serviceRecordRepository.findById(1L)).thenReturn(Optional.of(record));
        ServiceStatusRequest req = new ServiceStatusRequest(ServiceStatus.IN_PROGRESS, null, null);

        assertThatThrownBy(() -> serviceRecordService.updateStatus(1L, req))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("COMPLETED");
    }

    @Test
    void updateStatus_invalidTransition_throwsBadRequest() {
        ServiceRecord record = buildRecord(ServiceStatus.ON_HOLD);
        when(serviceRecordRepository.findById(1L)).thenReturn(Optional.of(record));
        ServiceStatusRequest req = new ServiceStatusRequest(ServiceStatus.COMPLETED, null, null);

        assertThatThrownBy(() -> serviceRecordService.updateStatus(1L, req))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("Invalid status transition");
    }

    @Test
    void getById_nonExistent_throwsNotFound() {
        when(serviceRecordRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> serviceRecordService.getById(999L))
                .isInstanceOf(com.vsms.exception.ResourceNotFoundException.class);
    }
}
