package com.vsms.service;

import com.vsms.dto.request.ServiceRecordRequest;
import com.vsms.dto.request.ServiceStatusRequest;
import com.vsms.dto.response.PagedResponse;
import com.vsms.dto.response.ServiceRecordResponse;
import com.vsms.entity.ServiceRecord;
import com.vsms.entity.Technician;
import com.vsms.enums.ServiceStatus;
import com.vsms.exception.BadRequestException;
import com.vsms.exception.ResourceNotFoundException;
import com.vsms.repository.ServiceRecordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ServiceRecordService {

    private final ServiceRecordRepository serviceRecordRepository;
    private final VehicleService vehicleService;
    private final ServiceTypeService serviceTypeService;
    private final TechnicianService technicianService;

    private static final Set<ServiceStatus> TERMINAL = EnumSet.of(ServiceStatus.COMPLETED, ServiceStatus.CANCELLED);

    @Transactional
    public ServiceRecordResponse create(ServiceRecordRequest req) {
        var vehicle = vehicleService.findById(req.getVehicleId());
        var serviceType = serviceTypeService.findById(req.getServiceTypeId());
        Technician technician = req.getTechnicianId() != null
                ? technicianService.findById(req.getTechnicianId()) : null;

        ServiceRecord record = ServiceRecord.builder()
                .vehicle(vehicle).serviceType(serviceType).technician(technician)
                .scheduledDate(req.getScheduledDate()).diagnosis(req.getDiagnosis())
                .notes(req.getNotes()).build();
        return toResponse(serviceRecordRepository.save(record));
    }

    public PagedResponse<ServiceRecordResponse> getAll(ServiceStatus status, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<ServiceRecord> p = status != null
                ? serviceRecordRepository.findByStatus(status, pageable)
                : serviceRecordRepository.findAll(pageable);
        return toPagedResponse(p);
    }

    public PagedResponse<ServiceRecordResponse> getByVehicle(Long vehicleId, int page, int size) {
        vehicleService.findById(vehicleId);
        return toPagedResponse(serviceRecordRepository.findByVehicleId(vehicleId,
                PageRequest.of(page, size, Sort.by("createdAt").descending())));
    }

    public PagedResponse<ServiceRecordResponse> getByTechnician(Long technicianId, int page, int size) {
        technicianService.findById(technicianId);
        return toPagedResponse(serviceRecordRepository.findByTechnicianId(technicianId,
                PageRequest.of(page, size, Sort.by("createdAt").descending())));
    }

    public ServiceRecordResponse getById(Long id) {
        return toResponse(findById(id));
    }

    public List<ServiceRecordResponse> getServiceHistory(Long vehicleId) {
        vehicleService.findById(vehicleId);
        return serviceRecordRepository.findByVehicleIdOrderByCreatedAtDesc(vehicleId).stream()
                .map(this::toResponse).collect(Collectors.toList());
    }

    @Transactional
    public ServiceRecordResponse updateStatus(Long id, ServiceStatusRequest req) {
        ServiceRecord record = findById(id);
        if (TERMINAL.contains(record.getStatus()))
            throw new BadRequestException("Cannot update a " + record.getStatus() + " record");
        validateTransition(record.getStatus(), req.getStatus());

        record.setStatus(req.getStatus());
        if (req.getNotes() != null) record.setNotes(req.getNotes());
        if (req.getResolution() != null) record.setResolution(req.getResolution());
        if (req.getStatus() == ServiceStatus.IN_PROGRESS && record.getStartedAt() == null)
            record.setStartedAt(LocalDateTime.now());
        if (req.getStatus() == ServiceStatus.COMPLETED)
            record.setCompletedAt(LocalDateTime.now());

        return toResponse(serviceRecordRepository.save(record));
    }

    @Transactional
    public ServiceRecordResponse assignTechnician(Long id, Long technicianId) {
        ServiceRecord record = findById(id);
        record.setTechnician(technicianService.findById(technicianId));
        return toResponse(serviceRecordRepository.save(record));
    }

    private void validateTransition(ServiceStatus from, ServiceStatus to) {
        boolean valid = switch (from) {
            case SCHEDULED -> to == ServiceStatus.IN_PROGRESS || to == ServiceStatus.CANCELLED;
            case IN_PROGRESS -> to == ServiceStatus.ON_HOLD || to == ServiceStatus.COMPLETED || to == ServiceStatus.CANCELLED;
            case ON_HOLD -> to == ServiceStatus.IN_PROGRESS || to == ServiceStatus.CANCELLED;
            default -> false;
        };
        if (!valid)
            throw new BadRequestException("Invalid status transition: " + from + " → " + to);
    }

    public ServiceRecord findById(Long id) {
        return serviceRecordRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ServiceRecord", "id", id));
    }

    public ServiceRecordResponse toResponse(ServiceRecord r) {
        String vehicleInfo = r.getVehicle().getYear() + " " + r.getVehicle().getMake() + " " + r.getVehicle().getModel();
        return ServiceRecordResponse.builder()
                .id(r.getId()).vehicleId(r.getVehicle().getId()).vehicleInfo(vehicleInfo)
                .technicianId(r.getTechnician() != null ? r.getTechnician().getId() : null)
                .technicianName(r.getTechnician() != null ? r.getTechnician().getUser().getFullName() : null)
                .serviceTypeId(r.getServiceType().getId()).serviceTypeName(r.getServiceType().getName())
                .status(r.getStatus()).diagnosis(r.getDiagnosis()).resolution(r.getResolution())
                .scheduledDate(r.getScheduledDate()).startedAt(r.getStartedAt()).completedAt(r.getCompletedAt())
                .laborCost(r.getLaborCost()).partsCost(r.getPartsCost()).totalCost(r.getTotalCost())
                .notes(r.getNotes()).createdAt(r.getCreatedAt())
                .build();
    }

    private PagedResponse<ServiceRecordResponse> toPagedResponse(Page<ServiceRecord> p) {
        return PagedResponse.<ServiceRecordResponse>builder()
                .content(p.getContent().stream().map(this::toResponse).collect(Collectors.toList()))
                .page(p.getNumber()).size(p.getSize())
                .totalElements(p.getTotalElements()).totalPages(p.getTotalPages()).last(p.isLast())
                .build();
    }
}
