package com.vsms.controller;

import com.vsms.dto.request.ServiceTypeRequest;
import com.vsms.dto.response.ServiceTypeResponse;
import com.vsms.service.ServiceTypeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/service-types")
@RequiredArgsConstructor
@Tag(name = "Service Types")
public class ServiceTypeController {

    private final ServiceTypeService serviceTypeService;

    @GetMapping
    @Operation(summary = "List active service types")
    public ResponseEntity<List<ServiceTypeResponse>> getActive() {
        return ResponseEntity.ok(serviceTypeService.getAllActive());
    }

    @GetMapping("/all")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    @Operation(summary = "List all service types including inactive")
    public ResponseEntity<List<ServiceTypeResponse>> getAll() {
        return ResponseEntity.ok(serviceTypeService.getAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get service type by ID")
    public ResponseEntity<ServiceTypeResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(serviceTypeService.getById(id));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    @Operation(summary = "Create service type")
    public ResponseEntity<ServiceTypeResponse> create(@Valid @RequestBody ServiceTypeRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(serviceTypeService.create(req));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    @Operation(summary = "Update service type")
    public ResponseEntity<ServiceTypeResponse> update(@PathVariable Long id, @Valid @RequestBody ServiceTypeRequest req) {
        return ResponseEntity.ok(serviceTypeService.update(id, req));
    }

    @PatchMapping("/{id}/toggle-status")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Toggle active status")
    public ResponseEntity<Void> toggleStatus(@PathVariable Long id) {
        serviceTypeService.toggleStatus(id);
        return ResponseEntity.noContent().build();
    }
}
