package com.vsms.service;

import com.vsms.dto.response.TechnicianResponse;
import com.vsms.entity.Technician;
import com.vsms.exception.ResourceNotFoundException;
import com.vsms.repository.TechnicianRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TechnicianService {

    private final TechnicianRepository technicianRepository;

    public List<TechnicianResponse> getAll() {
        return technicianRepository.findAll().stream()
                .map(this::toResponse).collect(Collectors.toList());
    }

    public List<TechnicianResponse> getAvailable() {
        return technicianRepository.findByAvailableTrue().stream()
                .map(this::toResponse).collect(Collectors.toList());
    }

    public TechnicianResponse getById(Long id) {
        return toResponse(findById(id));
    }

    @Transactional
    public TechnicianResponse updateSpecializations(Long id, String specializations) {
        Technician t = findById(id);
        t.setSpecializations(specializations);
        return toResponse(technicianRepository.save(t));
    }

    @Transactional
    public void toggleAvailability(Long id) {
        Technician t = findById(id);
        t.setAvailable(!t.isAvailable());
        technicianRepository.save(t);
    }

    public Technician findById(Long id) {
        return technicianRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Technician", "id", id));
    }

    public TechnicianResponse toResponse(Technician t) {
        return TechnicianResponse.builder()
                .id(t.getId()).userId(t.getUser().getId())
                .fullName(t.getUser().getFullName()).email(t.getUser().getEmail())
                .specializations(t.getSpecializations()).available(t.isAvailable())
                .build();
    }
}
