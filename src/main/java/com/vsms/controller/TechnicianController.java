package com.vsms.controller;

import com.vsms.dto.response.TechnicianResponse;
import com.vsms.service.TechnicianService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/technicians")
@RequiredArgsConstructor
@Tag(name = "Technicians")
public class TechnicianController {

    private final TechnicianService technicianService;

    @GetMapping
    @Operation(summary = "List all technicians")
    public ResponseEntity<List<TechnicianResponse>> getAll() {
        return ResponseEntity.ok(technicianService.getAll());
    }

    @GetMapping("/available")
    @Operation(summary = "List available technicians")
    public ResponseEntity<List<TechnicianResponse>> getAvailable() {
        return ResponseEntity.ok(technicianService.getAvailable());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get technician by ID")
    public ResponseEntity<TechnicianResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(technicianService.getById(id));
    }

    @PatchMapping("/{id}/specializations")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    @Operation(summary = "Update technician specializations")
    public ResponseEntity<TechnicianResponse> updateSpecializations(
            @PathVariable Long id, @RequestParam String specializations) {
        return ResponseEntity.ok(technicianService.updateSpecializations(id, specializations));
    }

    @PatchMapping("/{id}/toggle-availability")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    @Operation(summary = "Toggle technician availability")
    public ResponseEntity<Void> toggleAvailability(@PathVariable Long id) {
        technicianService.toggleAvailability(id);
        return ResponseEntity.noContent().build();
    }
}
