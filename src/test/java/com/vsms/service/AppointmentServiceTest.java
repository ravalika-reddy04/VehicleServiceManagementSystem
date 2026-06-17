package com.vsms.service;

import com.vsms.dto.request.AppointmentRequest;
import com.vsms.dto.response.AppointmentResponse;
import com.vsms.entity.*;
import com.vsms.enums.AppointmentStatus;
import com.vsms.exception.BadRequestException;
import com.vsms.repository.AppointmentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AppointmentServiceTest {

    @Mock private AppointmentRepository appointmentRepository;
    @Mock private VehicleService vehicleService;
    @Mock private ServiceTypeService serviceTypeService;
    @InjectMocks private AppointmentService appointmentService;

    private Vehicle vehicle;
    private Customer customer;
    private ServiceType serviceType;

    @BeforeEach
    void setUp() {
        customer = new Customer();
        customer.setId(1L); customer.setFirstName("John"); customer.setLastName("Smith");
        customer.setVehicles(new ArrayList<>());

        vehicle = new Vehicle();
        vehicle.setId(1L); vehicle.setCustomer(customer);
        vehicle.setMake("Toyota"); vehicle.setModel("Camry"); vehicle.setYear(2020);

        serviceType = new ServiceType();
        serviceType.setId(1L); serviceType.setName("Oil Change");
        serviceType.setEstimatedDurationMinutes(30);
        serviceType.setBasePrice(new BigDecimal("49.99")); serviceType.setActive(true);
    }

    @Test
    void book_futureDateTime_noConflict_createsAppointment() {
        LocalDateTime future = LocalDateTime.now().plusDays(1);
        AppointmentRequest req = new AppointmentRequest(1L, 1L, future, null);

        when(vehicleService.findById(1L)).thenReturn(vehicle);
        when(serviceTypeService.findById(1L)).thenReturn(serviceType);
        when(appointmentRepository.findConflicting(any(), any())).thenReturn(List.of());
        Appointment saved = new Appointment();
        saved.setId(1L); saved.setVehicle(vehicle); saved.setServiceType(serviceType);
        saved.setScheduledDateTime(future); saved.setEstimatedDurationMinutes(30);
        saved.setStatus(AppointmentStatus.PENDING);
        when(appointmentRepository.save(any())).thenReturn(saved);

        AppointmentResponse response = appointmentService.book(req);

        assertThat(response.getStatus()).isEqualTo(AppointmentStatus.PENDING);
        verify(appointmentRepository).save(any());
    }

    @Test
    void book_pastDateTime_throwsBadRequest() {
        LocalDateTime past = LocalDateTime.now().minusDays(1);
        AppointmentRequest req = new AppointmentRequest(1L, 1L, past, null);

        assertThatThrownBy(() -> appointmentService.book(req))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("future");
    }

    @Test
    void book_conflictingSlot_throwsBadRequest() {
        LocalDateTime future = LocalDateTime.now().plusDays(1);
        AppointmentRequest req = new AppointmentRequest(1L, 1L, future, null);

        when(vehicleService.findById(1L)).thenReturn(vehicle);
        when(serviceTypeService.findById(1L)).thenReturn(serviceType);
        Appointment conflict = new Appointment();
        conflict.setId(2L);
        when(appointmentRepository.findConflicting(any(), any())).thenReturn(List.of(conflict));

        assertThatThrownBy(() -> appointmentService.book(req))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("conflicts");
    }

    @Test
    void confirm_pendingAppointment_setsConfirmed() {
        Appointment appt = new Appointment();
        appt.setId(1L); appt.setVehicle(vehicle); appt.setServiceType(serviceType);
        appt.setScheduledDateTime(LocalDateTime.now().plusDays(1));
        appt.setEstimatedDurationMinutes(30); appt.setStatus(AppointmentStatus.PENDING);
        when(appointmentRepository.findById(1L)).thenReturn(Optional.of(appt));
        when(appointmentRepository.save(any())).thenReturn(appt);

        AppointmentResponse response = appointmentService.confirm(1L);

        verify(appointmentRepository).save(argThat(a -> a.getStatus() == AppointmentStatus.CONFIRMED));
    }

    @Test
    void cancel_completedAppointment_throwsBadRequest() {
        Appointment appt = new Appointment();
        appt.setId(1L); appt.setVehicle(vehicle); appt.setServiceType(serviceType);
        appt.setStatus(AppointmentStatus.COMPLETED);
        appt.setScheduledDateTime(LocalDateTime.now().minusDays(1));
        appt.setEstimatedDurationMinutes(30);
        when(appointmentRepository.findById(1L)).thenReturn(Optional.of(appt));

        assertThatThrownBy(() -> appointmentService.cancel(1L))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("COMPLETED");
    }
}
