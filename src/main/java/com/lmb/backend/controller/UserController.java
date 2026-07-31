package com.lmb.backend.controller;

import com.lmb.backend.dto.UserRegisterRequest;
import com.lmb.backend.entity.User;
import com.lmb.backend.enums.RoleUser;
import com.lmb.backend.repository.UserRepository;
import com.lmb.backend.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/users")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    // Super Admin melihat daftar seluruh karyawan
    @GetMapping
    public List<User> getAllUsers() {
        return userService.getAllUsers();
    }

    // Super Admin mendaftarkan user baru menggunakan DTO
    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@Valid @RequestBody UserRegisterRequest request) {
        try {
            User savedUser = userService.registerUser(request);
            return ResponseEntity.ok(savedUser);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // Super Admin mengubah role user yang sudah ada
    @PutMapping("/{userId}/update-role")
    public ResponseEntity<?> updateRoleUser(
            @PathVariable Long userId,
            @RequestParam Long newRoleId
    ) {
        try {
            User updatedUser = userService.updateRole(userId, newRoleId);
            return ResponseEntity.ok("Role untuk user " + updatedUser.getUsername() + " berhasil diubah.");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // Endpoint untuk Petugas 1 (Role spesifik)
    @GetMapping("/by-role")
    public ResponseEntity<List<User>> getUsersByRole(@RequestParam Long roleId) {
        List<User> users = userRepository.findByRoleId(roleId);
        return ResponseEntity.ok(users);
    }

    // Endpoint untuk Petugas 2 (Gabungan Owner ID 1 & Oprational ID 3)
    @GetMapping("/petugas-pendukung")
    public ResponseEntity<List<User>> getPetugasPendukung() {
        // Masukkan ID role Owner dan Oprational sesuai database Anda (contoh: 1 dan 3)
        List<User> users = userRepository.findByRoleIds(List.of(1L, 3L));
        return ResponseEntity.ok(users);
    }
}