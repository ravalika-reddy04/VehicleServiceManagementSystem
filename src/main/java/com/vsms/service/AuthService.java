package com.vsms.service;

import com.vsms.dto.request.LoginRequest;
import com.vsms.dto.request.RegisterRequest;
import com.vsms.dto.response.AuthResponse;
import com.vsms.entity.Role;
import com.vsms.entity.User;
import com.vsms.enums.RoleName;
import com.vsms.exception.BadRequestException;
import com.vsms.exception.ConflictException;
import com.vsms.exception.ResourceNotFoundException;
import com.vsms.repository.RoleRepository;
import com.vsms.repository.UserRepository;
import com.vsms.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authManager;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    public AuthResponse login(LoginRequest req) {
        Authentication auth = authManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.getEmail(), req.getPassword()));
        String token = jwtTokenProvider.generateToken(auth);
        User user = userRepository.findByEmail(req.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", req.getEmail()));
        return buildAuthResponse(token, user);
    }

    @Transactional
    public AuthResponse register(RegisterRequest req) {
        if (userRepository.existsByEmail(req.getEmail()))
            throw new ConflictException("Email already registered: " + req.getEmail());

        Set<Role> roles = new HashSet<>();
        if (req.getRoles() == null || req.getRoles().isEmpty()) {
            roles.add(findRole(RoleName.ROLE_TECHNICIAN));
        } else {
            for (String r : req.getRoles()) {
                RoleName roleName;
                try {
                    roleName = RoleName.valueOf("ROLE_" + r.toUpperCase());
                } catch (IllegalArgumentException e) {
                    throw new BadRequestException("Invalid role: " + r);
                }
                roles.add(findRole(roleName));
            }
        }

        User user = userRepository.save(User.builder()
                .firstName(req.getFirstName())
                .lastName(req.getLastName())
                .email(req.getEmail())
                .password(passwordEncoder.encode(req.getPassword()))
                .phone(req.getPhone())
                .roles(roles)
                .build());

        String token = jwtTokenProvider.generateToken(
                new UsernamePasswordAuthenticationToken(req.getEmail(), null, Set.of()));
        return buildAuthResponse(token, user);
    }

    private Role findRole(RoleName name) {
        return roleRepository.findByName(name)
                .orElseThrow(() -> new ResourceNotFoundException("Role", "name", name));
    }

    private AuthResponse buildAuthResponse(String token, User user) {
        Set<String> roles = user.getRoles().stream()
                .map(r -> r.getName().name()).collect(Collectors.toSet());
        return AuthResponse.builder()
                .token(token).tokenType("Bearer")
                .userId(user.getId()).email(user.getEmail())
                .fullName(user.getFullName()).roles(roles)
                .build();
    }
}
