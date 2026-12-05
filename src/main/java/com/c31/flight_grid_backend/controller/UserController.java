package com.c31.flight_grid_backend.controller;

import com.c31.flight_grid_backend.dto.request.SaveUserRequest;
import com.c31.flight_grid_backend.dto.request.UpdateUserStatusRequest;
import com.c31.flight_grid_backend.dto.response.UserResponse;
import com.c31.flight_grid_backend.service.IUserService;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/users")
@PreAuthorize("hasAuthority('admin')")
public class UserController {

    private final IUserService userService;

    // ========================================
    // DANH SÁCH TÀI KHOẢN
    // ========================================

    @GetMapping
    public ResponseEntity<List<UserResponse>> getAllUsers() {

        return ResponseEntity.ok(
                userService.getAllUsers()
        );
    }

    // ========================================
    // THÊM TÀI KHOẢN
    // ========================================

    @PostMapping
    public ResponseEntity<UserResponse> createUser(
            @RequestBody SaveUserRequest request
    ) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(userService.createUser(request));
    }

    // ========================================
    // CẬP NHẬT TÀI KHOẢN
    // ========================================

    @PutMapping("/{id}")
    public ResponseEntity<UserResponse> updateUser(
            @PathVariable Long id,
            @RequestBody SaveUserRequest request
    ) {

        return ResponseEntity.ok(
                userService.updateUser(id, request)
        );
    }

    // ========================================
    // KHÓA / MỞ KHÓA TÀI KHOẢN
    // ========================================

    @PatchMapping("/{id}/status")
    public ResponseEntity<UserResponse> updateUserStatus(
            @PathVariable Long id,
            @RequestBody UpdateUserStatusRequest request
    ) {

        return ResponseEntity.ok(
                userService.updateUserStatus(id, request)
        );
    }
}