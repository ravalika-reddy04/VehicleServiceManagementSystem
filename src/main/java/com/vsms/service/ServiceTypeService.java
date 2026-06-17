package com.vsms.service;

import com.vsms.dto.request.ServiceTypeRequest;
import com.vsms.dto.response.ServiceTypeResponse;
import com.vsms.entity.ServiceType;
import com.vsms.exception.ConflictException;
import com.vsms.exception.ResourceNotFoundException;
import com.vsms.repository.ServiceTypeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ServiceTypeService {

    private final ServiceTypeRepository serviceTypeRepository;

    public List<ServiceTypeResponse> getAllActive() {
        return serviceTypeRepository.findByActiveTrue().stream()
                .map(this::toResponse).collect(Collectors.toList());
    }

    public List<ServiceTypeResponse> getAll() {
        return serviceTypeRepository.findAll().stream()
                .map(this::toResponse).collect(Collectors.toList());
    }

    public ServiceTypeResponse getById(Long id) {
        return toResponse(findById(id));
    }

    @Transactional
    public ServiceTypeResponse create(ServiceTypeRequest req) {
        if (serviceTypeRepository.existsByName(req.getName()))
            throw new ConflictException("Service type already exists: " + req.getName());
        return toResponse(serviceTypeRepository.save(ServiceType.builder()
                .name(req.getName()).description(req.getDescription())
                .estimatedDurationMinutes(req.getEstimatedDurationMinutes())
                .basePrice(req.getBasePrice()).active(true).build()));
    }

    @Transactional
    public ServiceTypeResponse update(Long id, ServiceTypeRequest req) {
        ServiceType st = findById(id);
        st.setName(req.getName()); st.setDescription(req.getDescription());
        st.setEstimatedDurationMinutes(req.getEstimatedDurationMinutes());
        st.setBasePrice(req.getBasePrice());
        return toResponse(serviceTypeRepository.save(st));
    }

    @Transactional
    public void toggleStatus(Long id) {
        ServiceType st = findById(id);
        st.setActive(!st.isActive());
        serviceTypeRepository.save(st);
    }

    public ServiceType findById(Long id) {
        return serviceTypeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ServiceType", "id", id));
    }

    public ServiceTypeResponse toResponse(ServiceType st) {
        return ServiceTypeResponse.builder()
                .id(st.getId()).name(st.getName()).description(st.getDescription())
                .estimatedDurationMinutes(st.getEstimatedDurationMinutes())
                .basePrice(st.getBasePrice()).active(st.isActive()).build();
    }
}
