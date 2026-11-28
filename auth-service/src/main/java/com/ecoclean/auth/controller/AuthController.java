package com.ecoclean.auth.controller;

import com.ecoclean.auth.dto.*;
import com.ecoclean.auth.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/register-driver")
    public ResponseEntity<UserResponse> registerDriver(@Valid @RequestBody RegisterDriverRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.registerDriver(request));
    }

    @GetMapping("/validate-token")
    public ResponseEntity<Map<String, Object>> validateToken(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("valid", false));
        }
        return ResponseEntity.ok(Map.of(
            "valid", true,
            "email", authentication.getName(),
            "role", authentication.getAuthorities().iterator().next().getAuthority()
        ));
    }

    @GetMapping("/me")
    public ResponseEntity<UserResponse> getCurrentUser(Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        return ResponseEntity.ok(authService.getCurrentUser(authentication.getName()));
    }

    @GetMapping("/admin/drivers/pending")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<UserResponse>> getPendingDrivers() {
        return ResponseEntity.ok(authService.getPendingDrivers());
    }

    @PutMapping("/admin/drivers/{id}/approve")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserResponse> approveDriver(@PathVariable("id") Long id) {
        return ResponseEntity.ok(authService.approveDriver(id));
    }

    @PutMapping("/admin/drivers/{id}/reject")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserResponse> rejectDriver(@PathVariable("id") Long id) {
        return ResponseEntity.ok(authService.rejectDriver(id));
    }

    @GetMapping("/drivers")
    public ResponseEntity<List<UserResponse>> getAllApprovedDrivers() {
        return ResponseEntity.ok(authService.getAllApprovedDrivers());
    }

    @GetMapping("/admin/drivers")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<UserResponse>> getAllDrivers() {
        return ResponseEntity.ok(authService.getAllApprovedDrivers());
    }

    @PutMapping("/drivers/{id}/toggle-active")
    @PreAuthorize("hasAnyRole('ADMIN','DRIVER')")
    public ResponseEntity<UserResponse> toggleActiveDriver(@PathVariable("id") Long id) {
        return ResponseEntity.ok(authService.toggleActive(id));
    }

    @DeleteMapping("/users/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteUser(@PathVariable("id") Long id) {
        authService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/profile")
    public ResponseEntity<UserResponse> updateProfile(Authentication authentication, @RequestBody UserResponse updateDto) {
        if (authentication == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        return ResponseEntity.ok(authService.updateProfile(authentication.getName(), updateDto));
    }
}
