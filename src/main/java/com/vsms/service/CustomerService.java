package com.vsms.service;

import com.vsms.dto.request.CustomerRequest;
import com.vsms.dto.response.CustomerResponse;
import com.vsms.dto.response.PagedResponse;
import com.vsms.entity.Customer;
import com.vsms.exception.ConflictException;
import com.vsms.exception.ResourceNotFoundException;
import com.vsms.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerRepository customerRepository;

    public PagedResponse<CustomerResponse> getAll(String search, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<Customer> p = StringUtils.hasText(search)
                ? customerRepository.search(search, pageable)
                : customerRepository.findAll(pageable);
        return toPagedResponse(p);
    }

    public CustomerResponse getById(Long id) {
        return toResponse(findById(id));
    }

    @Transactional
    public CustomerResponse create(CustomerRequest req) {
        if (customerRepository.existsByEmail(req.getEmail()))
            throw new ConflictException("Email already registered: " + req.getEmail());
        return toResponse(customerRepository.save(Customer.builder()
                .firstName(req.getFirstName()).lastName(req.getLastName())
                .email(req.getEmail()).phone(req.getPhone()).address(req.getAddress())
                .build()));
    }

    @Transactional
    public CustomerResponse update(Long id, CustomerRequest req) {
        Customer c = findById(id);
        if (!c.getEmail().equals(req.getEmail()) && customerRepository.existsByEmail(req.getEmail()))
            throw new ConflictException("Email already in use: " + req.getEmail());
        c.setFirstName(req.getFirstName());
        c.setLastName(req.getLastName());
        c.setEmail(req.getEmail());
        c.setPhone(req.getPhone());
        c.setAddress(req.getAddress());
        return toResponse(customerRepository.save(c));
    }

    @Transactional
    public void delete(Long id) {
        customerRepository.delete(findById(id));
    }

    public Customer findById(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", "id", id));
    }

    public CustomerResponse toResponse(Customer c) {
        return CustomerResponse.builder()
                .id(c.getId()).firstName(c.getFirstName()).lastName(c.getLastName())
                .email(c.getEmail()).phone(c.getPhone()).address(c.getAddress())
                .vehicleCount(c.getVehicles().size()).createdAt(c.getCreatedAt())
                .build();
    }

    private PagedResponse<CustomerResponse> toPagedResponse(Page<Customer> p) {
        return PagedResponse.<CustomerResponse>builder()
                .content(p.getContent().stream().map(this::toResponse).collect(Collectors.toList()))
                .page(p.getNumber()).size(p.getSize())
                .totalElements(p.getTotalElements()).totalPages(p.getTotalPages()).last(p.isLast())
                .build();
    }
}
