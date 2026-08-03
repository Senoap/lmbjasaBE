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
                        "role", admin.getRoleUser(),
                        "isFirstLogin", false // Super admin biasanya dianggap aman / tidak wajib
                ));
            }
        }

        // 2. Jika tidak ditemukan di Super Admin, cek ke tabel User biasa
        // 2. Jika tidak ditemukan di Super Admin, cek ke tabel User biasa
        Optional<User> userOpt = userRepository.findByUsername(request.getUsername());
        if (userOpt.isPresent()) {
            User user = userOpt.get();

            if (user.getPassword() != null && encoder.matches(request.getPassword(), user.getPassword())) {
                String roleName = "CUSTOMER";
                if (user.getRole() != null && user.getRole().getNamaRole() != null) {
                    roleName = user.getRole().getNamaRole();
                }

                // 🛑 CEK AMAN: Hindari null dengan memberikan nilai default
                String namaLengkap = user.getNamaLengkap() != null ? user.getNamaLengkap() : "";
                boolean isFirstLogin = user.getIsFirstLogin() != null ? user.getIsFirstLogin() : false;

                return ResponseEntity.ok(Map.of(
                        "status", "success",
                        "message", "Login berhasil!",
                        "userId", user.getId(),
                        "namaLengkap", namaLengkap,
                        "role", roleName,
                        "isFirstLogin", isFirstLogin // 👈 Aman dari NullPointerException
                ));
            }
        }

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

    // Endpoint Ganti Password Standar (Dengan verifikasi password lama)
    @PostMapping("/change-password")
    public ResponseEntity<?> changePassword(@RequestBody ChangePasswordRequest request) {
        Optional<User> userOpt = userRepository.findById(request.getUserId());

        if (userOpt.isPresent()) {
            User user = userOpt.get();

            if (user.getPassword() != null && encoder.matches(request.getOldPassword(), user.getPassword())) {
                user.setPassword(encoder.encode(request.getNewPassword()));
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

    // Endpoint Ganti Password Wajib untuk Login Pertama Kali (Tanpa Password Lama)
    @PostMapping("/change-password-first-time")
    public ResponseEntity<?> changePasswordFirstTime(@RequestBody ChangePasswordRequest request) {
        Optional<User> userOpt = userRepository.findById(request.getUserId());

        if (userOpt.isPresent()) {
            User user = userOpt.get();

            // 1. Enkripsi dan simpan password baru
            user.setPassword(encoder.encode(request.getNewPassword()));

            // 2. 🛑 KUNCI UTAMA: Ubah isFirstLogin jadi false agar user tidak terkunci lagi di masa depan
            user.setIsFirstLogin(false);

            userRepository.save(user);

            return ResponseEntity.ok(Map.of(
                    "status", "success",
                    "message", "Password wajib berhasil diubah!"
            ));
        }

        return ResponseEntity.status(404).body(Map.of(
                "status", "error",
                "message", "Pengguna tidak ditemukan!"
        ));
    }
}