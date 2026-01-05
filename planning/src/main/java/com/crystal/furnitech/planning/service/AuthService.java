package com.crystal.furnitech.planning.service;

import com.crystal.furnitech.planning.dto.AuthRequest;
import com.crystal.furnitech.planning.dto.AuthResponse;
import com.crystal.furnitech.planning.dto.RegisterRequest;
import com.crystal.furnitech.planning.model.Permission;
import com.crystal.furnitech.planning.model.User;
import com.crystal.furnitech.planning.repository.planning.PermissionRepository;
import com.crystal.furnitech.planning.repository.planning.UserRepository;
import com.crystal.furnitech.planning.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PermissionRepository permissionRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authManager;
    private final JwtService jwtService;

    public AuthResponse register(RegisterRequest request) {
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new RuntimeException("Email already in use");
        }

        // default permission(s) for new user
        Permission viewPerm = permissionRepository
                .findByCode("PLANNING_VIEW")
                .orElseGet(() -> permissionRepository.save(
                        Permission.builder()
                                .code("PLANNING_VIEW")
                                .description("Can view planning screens")
                                .build()
                ));

        User user = User.builder()
                .name(request.getName())
                .surname(request.getSurname())
                .mobile(request.getMobile())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role("USER")
                .permissions(Set.of(viewPerm))
                .build();

        userRepository.save(user);

        String token = jwtService.generateToken(user);
        List<String> permissionCodes = user.getPermissions()
                .stream()
                .map(Permission::getCode)
                .toList();
        return new AuthResponse(token, user.getId(), user.getName(), user.getEmail(), user.getRole(), permissionCodes);
    }

    public AuthResponse login(AuthRequest request) {
        authManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));

        String token = jwtService.generateToken(user);
        List<String> permissionCodes = user.getPermissions()
                .stream()
                .map(Permission::getCode)
                .toList();

        return new AuthResponse(token, user.getId(), user.getName(), user.getEmail(), user.getRole(), permissionCodes);
    }
}
