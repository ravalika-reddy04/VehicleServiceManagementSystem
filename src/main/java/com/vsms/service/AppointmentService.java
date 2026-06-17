package com.vsms.service;

import com.vsms.dto.request.AppointmentRequest;
import com.vsms.dto.response.AppointmentResponse;
import com.vsms.dto.response.PagedResponse;
import com.vsms.entity.Appointment;
import com.vsms.entity.ServiceType;
import com.vsms.enums.AppointmentStatus;
import com.vsms.exception.BadRequestException;
import com.vsms.exception.ResourceNotFoundException;
import com.vsms.repository.AppointmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final VehicleService vehicleService;
    private final ServiceTypeService serviceTypeService;

    @Transactional
    public AppointmentResponse book(AppointmentRequest req) {
        if (req.getScheduledDateTime().isBefore(LocalDateTime.now()))
            throw new BadRequestException("Appointment must be scheduled in the future");

        var vehicle = vehicleService.findById(req.getVehicleId());
        ServiceType serviceType = serviceTypeService.findById(req.getServiceTypeId());
        LocalDateTime end = req.getScheduledDateTime().plusMinutes(serviceType.getEstimatedDurationMinutes());

        var conflicts = appointmentRepository.findConflicting(req.getScheduledDateTime(), end);
        if (!conflicts.isEmpty())
            throw new BadRequestException("Time slot conflicts with an existing appointment");

        Appointment appt = Appointment.builder()
                .vehicle(vehicle).serviceType(serviceType)
                .scheduledDateTime(req.getScheduledDateTime())
                .estimatedDurationMinutes(serviceType.getEstimatedDurationMinutes())
                .notes(req.getNotes()).build();
        return toResponse(appointmentRepository.save(appt));
    }

    public PagedResponse<AppointmentResponse> getAll(AppointmentStatus status, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("scheduledDateTime").descending());
        Page<Appointment> p = status != null
                ? appointmentRepository.findByStatus(status, pageable)
                : appointmentRepository.findAll(pageable);
        return toPagedResponse(p);
    }

    public PagedResponse<AppointmentResponse> getByVehicle(Long vehicleId, int page, int size) {
        vehicleService.findById(vehicleId);
        return toPagedResponse(appointmentRepository.findByVehicleId(vehicleId,
                PageRequest.of(page, size, Sort.by("scheduledDateTime").descending())));
    }

    public AppointmentResponse getById(Long id) {
        return toResponse(findById(id));
    }

    @Transactional
    public AppointmentResponse confirm(Long id) {
        Appointment a = findById(id);
        if (a.getStatus() != AppointmentStatus.PENDING)
            throw new BadRequestException("Only PENDING appointments can be confirmed");
        a.setStatus(AppointmentStatus.CONFIRMED);
        return toResponse(appointmentRepository.save(a));
    }

    @Transactional
    public AppointmentResponse cancel(Long id) {
        Appointment a = findById(id);
        if (a.getStatus() == AppointmentStatus.COMPLETED || a.getStatus() == AppointmentStatus.CANCELLED)
            throw new BadRequestException("Cannot cancel a " + a.getStatus() + " appointment");
        a.setStatus(AppointmentStatus.CANCELLED);
        return toResponse(appointmentRepository.save(a));
    }

    public Appointment findById(Long id) {
        return appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment", "id", id));
    }

    public AppointmentResponse toResponse(Appointment a) {
        String vehicleInfo = a.getVehicle().getYear() + " " + a.getVehicle().getMake() + " " + a.getVehicle().getModel();
        return AppointmentResponse.builder()
                .id(a.getId()).vehicleId(a.getVehicle().getId()).vehicleInfo(vehicleInfo)
                .customerName(a.getVehicle().getCustomer().getFullName())
                .serviceTypeId(a.getServiceType().getId()).serviceTypeName(a.getServiceType().getName())
                .scheduledDateTime(a.getScheduledDateTime())
                .estimatedDurationMinutes(a.getEstimatedDurationMinutes())
                .status(a.getStatus()).notes(a.getNotes()).createdAt(a.getCreatedAt())
                .build();
    }

    private PagedResponse<AppointmentResponse> toPagedResponse(Page<Appointment> p) {
        return PagedResponse.<AppointmentResponse>builder()
                .content(p.getContent().stream().map(this::toResponse).collect(Collectors.toList()))
                .page(p.getNumber()).size(p.getSize())
                .totalElements(p.getTotalElements()).totalPages(p.getTotalPages()).last(p.isLast())
                .build();
    }
}
