package com.vsms.controller;

import com.vsms.dto.request.ServiceRecordRequest;
import com.vsms.dto.request.ServiceStatusRequest;
import com.vsms.dto.response.PagedResponse;
import com.vsms.dto.response.ServiceRecordResponse;
import com.vsms.enums.ServiceStatus;
import com.vsms.service.ServiceRecordService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/service-records")
@RequiredArgsConstructor
@Tag(name = "Service Records")
public class ServiceRecordController {

    private final ServiceRecordService serviceRecordService;

    @PostMapping
    @Operation(summary = "Create a service record")
    public ResponseEntity<ServiceRecordResponse> create(@Valid @RequestBody ServiceRecordRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(serviceRecordService.create(req));
    }

    @GetMapping
    @Operation(summary = "List all service records (filterable by status)")
    public ResponseEntity<PagedResponse<ServiceRecordResponse>> getAll(
            @RequestParam(required = false) ServiceStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(serviceRecordService.getAll(status, page, size));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get service record by ID")
    public ResponseEntity<ServiceRecordResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(serviceRecordService.getById(id));
    }

    @GetMapping("/vehicle/{vehicleId}")
    @Operation(summary = "Get service records by vehicle")
    public ResponseEntity<PagedResponse<ServiceRecordResponse>> getByVehicle(
            @PathVariable Long vehicleId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(serviceRecordService.getByVehicle(vehicleId, page, size));
    }

    @GetMapping("/vehicle/{vehicleId}/history")
    @Operation(summary = "Full service history for a vehicle")
    public ResponseEntity<List<ServiceRecordResponse>> getHistory(@PathVariable Long vehicleId) {
        return ResponseEntity.ok(serviceRecordService.getServiceHistory(vehicleId));
    }

    @GetMapping("/technician/{technicianId}")
    @Operation(summary = "Get service records assigned to a technician")
    public ResponseEntity<PagedResponse<ServiceRecordResponse>> getByTechnician(
            @PathVariable Long technicianId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(serviceRecordService.getByTechnician(technicianId, page, size));
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Update service record status")
    public ResponseEntity<ServiceRecordResponse> updateStatus(@PathVariable Long id,
                                                               @Valid @RequestBody ServiceStatusRequest req) {
        return ResponseEntity.ok(serviceRecordService.updateStatus(id, req));
    }

    @PatchMapping("/{id}/assign/{technicianId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    @Operation(summary = "Assign technician to service record")
    public ResponseEntity<ServiceRecordResponse> assignTechnician(@PathVariable Long id,
                                                                   @PathVariable Long technicianId) {
        return ResponseEntity.ok(serviceRecordService.assignTechnician(id, technicianId));
    }
}
