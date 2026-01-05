package com.crystal.furnitech.planning.controller;

import com.crystal.furnitech.planning.dto.*;
import com.crystal.furnitech.planning.model.User;
import com.crystal.furnitech.planning.model.Permission;
import com.crystal.furnitech.planning.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import java.util.List;
import java.time.Duration;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:3000") // React dev server
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@RequestBody RegisterRequest request) {
        return ResponseEntity.ok(authService.register(request));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody AuthRequest request) {

        // 1. Authenticate + generate token using your service
        AuthResponse authResponse = authService.login(request);
        // authResponse.getToken(), getEmail(), getRole()

        // 2. Put token into HttpOnly cookie
        ResponseCookie jwtCookie = ResponseCookie.from("jwt", authResponse.getToken())
                .httpOnly(true)        // JS can't read it → safer
                .secure(false)         // ⚠️ set true in prod with HTTPS
                .path("/")             // valid for all paths
                .maxAge(60 * 60)       // 1 hour
                .sameSite("Lax")       // basic CSRF protection
                .build();

        // 3. Option A: don't expose token in JSON anymore
        List<String> permissionCodes = authResponse.getPermissions();
        AuthResponse safeBody = new AuthResponse(
                null,
                authResponse.getId(),
                authResponse.getName(),// no token in body

                authResponse.getEmail(),
                authResponse.getRole(),
                permissionCodes

        );

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, jwtCookie.toString())
                .body(safeBody);
    }


    @GetMapping("/me")
    public ResponseEntity<?> me(@AuthenticationPrincipal User user) {
        if (user == null) {
            return ResponseEntity.status(401).body("Not authenticated");
        }

        List<String> permissionCodes = user.getPermissions()
                .stream()
                .map(Permission::getCode)
                .toList();

        AuthResponse response = new AuthResponse(
                null,
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole(),
                permissionCodes
        );

        return ResponseEntity.ok(response);
    }
    @PostMapping("/logout")
    public ResponseEntity<String> logout() {
        // 1. Create a new Cookie object with the same name.
        ResponseCookie jwtCookie = ResponseCookie.from("jwt", null)
                .httpOnly(true)        // JS can't read it → safer
                .secure(false)         // ⚠️ set true in prod with HTTPS
                .path("/")             // valid for all paths
                .maxAge(0)
                .sameSite("Lax")       // basic CSRF protection
                .build();

        // 5. Send a success response.
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, jwtCookie.toString())
                .body("Logout successful. JWT cookie deleted.");
    }
}
