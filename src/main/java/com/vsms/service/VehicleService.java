package com.vsms.service;

import com.vsms.dto.request.VehicleRequest;
import com.vsms.dto.response.PagedResponse;
import com.vsms.dto.response.VehicleResponse;
import com.vsms.entity.Vehicle;
import com.vsms.exception.BadRequestException;
import com.vsms.exception.ConflictException;
import com.vsms.exception.ResourceNotFoundException;
import com.vsms.repository.VehicleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class VehicleService {

    private final VehicleRepository vehicleRepository;
    private final CustomerService customerService;

    public PagedResponse<VehicleResponse> getAll(int page, int size) {
        Page<Vehicle> p = vehicleRepository.findAll(PageRequest.of(page, size, Sort.by("createdAt").descending()));
        return toPagedResponse(p);
    }

    public VehicleResponse getById(Long id) {
        return toResponse(findById(id));
    }

    public List<VehicleResponse> getByCustomer(Long customerId) {
        customerService.findById(customerId);
        return vehicleRepository.findByCustomerId(customerId).stream()
                .map(this::toResponse).collect(Collectors.toList());
    }

    @Transactional
    public VehicleResponse create(VehicleRequest req) {
        if (req.getVin() != null && vehicleRepository.existsByVin(req.getVin()))
            throw new ConflictException("VIN already registered: " + req.getVin());
        Vehicle v = Vehicle.builder()
                .customer(customerService.findById(req.getCustomerId()))
                .make(req.getMake()).model(req.getModel()).year(req.getYear())
                .vin(req.getVin()).licensePlate(req.getLicensePlate())
                .color(req.getColor()).mileage(req.getMileage() != null ? req.getMileage() : 0)
                .build();
        return toResponse(vehicleRepository.save(v));
    }

    @Transactional
    public VehicleResponse update(Long id, VehicleRequest req) {
        Vehicle v = findById(id);
        if (req.getVin() != null && !req.getVin().equals(v.getVin()) && vehicleRepository.existsByVin(req.getVin()))
            throw new ConflictException("VIN already registered: " + req.getVin());
        v.setMake(req.getMake()); v.setModel(req.getModel()); v.setYear(req.getYear());
        v.setVin(req.getVin()); v.setLicensePlate(req.getLicensePlate());
        v.setColor(req.getColor());
        if (req.getMileage() != null) {
            if (req.getMileage() < v.getMileage())
                throw new BadRequestException("New mileage cannot be less than current mileage");
            v.setMileage(req.getMileage());
        }
        return toResponse(vehicleRepository.save(v));
    }

    @Transactional
    public void delete(Long id) {
        vehicleRepository.delete(findById(id));
    }

    public Vehicle findById(Long id) {
        return vehicleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle", "id", id));
    }

    public VehicleResponse toResponse(Vehicle v) {
        return VehicleResponse.builder()
                .id(v.getId()).customerId(v.getCustomer().getId())
                .customerName(v.getCustomer().getFullName())
                .make(v.getMake()).model(v.getModel()).year(v.getYear())
                .vin(v.getVin()).licensePlate(v.getLicensePlate())
                .color(v.getColor()).mileage(v.getMileage()).createdAt(v.getCreatedAt())
                .build();
    }

    private PagedResponse<VehicleResponse> toPagedResponse(Page<Vehicle> p) {
        return PagedResponse.<VehicleResponse>builder()
                .content(p.getContent().stream().map(this::toResponse).collect(Collectors.toList()))
                .page(p.getNumber()).size(p.getSize())
                .totalElements(p.getTotalElements()).totalPages(p.getTotalPages()).last(p.isLast())
                .build();
    }
}
