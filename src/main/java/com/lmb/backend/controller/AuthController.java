package com.lmb.backend.controller;

import com.lmb.backend.dto.ChangePasswordRequest;
import com.lmb.backend.entity.SuperAdministrator;
import com.lmb.backend.entity.User;
import com.lmb.backend.repository.SuperAdminRepository;
import com.lmb.backend.repository.UserRepository;
import com.lmb.backend.dto.LoginRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/auth")
@CrossOrigin(origins = "http://localhost:5173")
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private SuperAdminRepository superAdminRepository;

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        // 1. Cek ke tabel Super Admin terlebih dahulu (tbl_admin)
        Optional<SuperAdministrator> adminOpt = superAdminRepository.findByUsername(request.getUsername());
        if (adminOpt.isPresent()) {
            SuperAdministrator admin = adminOpt.get();
            if (admin.getPassword() != null && encoder.matches(request.getPassword(), admin.getPassword())) {
                return ResponseEntity.ok(Map.of(
                        "status", "success",
                        "message", "Login Super Admin berhasil!",
                        "userId", admin.getId(),
                        "namaLengkap", admin.getNamaLengkap(),
                        "role", admin.getRoleUser()
                ));
            }
        }

        // 2. Jika tidak ditemukan di Super Admin, cek ke tabel User biasa (tbl_user / karyawan / customer)
        Optional<User> userOpt = userRepository.findByUsername(request.getUsername());
        if (userOpt.isPresent()) {
            User user = userOpt.get();

            // Gunakan encoder.matches karena password user sudah di-hash pakai BCrypt saat register
            if (user.getPassword() != null && encoder.matches(request.getPassword(), user.getPassword())) {

                // AMBIL ROLE ASLI DARI DATABASE (Relasi User -> Role)
                String roleName = "CUSTOMER"; // Default amannya
                if (user.getRole() != null && user.getRole().getNamaRole() != null) {
                    roleName = user.getRole().getNamaRole(); // Bisa jadi OWNER, ADMIN, CUSTOMER, dll.
                }

                return ResponseEntity.ok(Map.of(
                        "status", "success",
                        "message", "Login berhasil!",
                        "userId", user.getId(),
                        "namaLengkap", user.getNamaLengkap(),
                        "role", roleName // <-- Role-nya sekarang dinamis sesuai database!
                ));
            }
        }

        // Jika kombinasi username dan password tidak ditemukan di kedua tabel
        return ResponseEntity.status(401).body(Map.of(
                "status", "error",
                "message", "Username atau password salah!"
        ));
    }

    // Endpoint Logout
    @PostMapping("/logout")
    public ResponseEntity<?> logout() {
        return ResponseEntity.ok(Map.of(
                "status", "success",
                "message", "Logout berhasil."
        ));
    }

    // Endpoint Ganti Password
    @PostMapping("/change-password")
    public ResponseEntity<?> changePassword(@RequestBody ChangePasswordRequest request) {
        Optional<User> userOpt = userRepository.findById(request.getUserId());

        if (userOpt.isPresent()) {
            User user = userOpt.get();

            if (user.getPassword() != null && user.getPassword().equals(request.getOldPassword())) {
                user.setPassword(request.getNewPassword());
                userRepository.save(user);

                return ResponseEntity.ok(Map.of(
                        "status", "success",
                        "message", "Password berhasil diubah!"
                ));
            } else {
                return ResponseEntity.status(400).body(Map.of(
                        "status", "error",
                        "message", "Password lama salah!"
                ));
            }
        }

        return ResponseEntity.status(404).body(Map.of(
                "status", "error",
                "message", "Pengguna tidak ditemukan!"
        ));
    }
}