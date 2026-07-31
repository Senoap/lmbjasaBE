package com.lmb.backend.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.context.ApplicationContext;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/super-admin")
public class SuperAdminController {

    @Autowired
    private ApplicationContext appContext;

    // Endpoint untuk melakukan Restart Service secara jarak jauh
    @PostMapping("/restart")
    public ResponseEntity<?> restartService(@RequestParam String secretKey) {
        // Validasi kunci rahasia super admin agar tidak sembarangan orang bisa restart
        String MASTER_KEY = "LMB_SUPER_ADMIN_SECURE_2026";
        if (!secretKey.equals(MASTER_KEY)) {
            return ResponseEntity.status(403).body("Akses ditolak: Secret Key salah!");
        }

        // Kirim respons sukses dulu ke klien, baru matikan aplikasi di background
        CompletableFuture.runAsync(() -> {
            try {
                // Jeda 1 detik agar respons HTTP sempat terkirim ke pemanggil
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }

            // Mematikan aplikasi secara bersih
            SpringApplication.exit(appContext, () -> 0);
            System.exit(0);
        });

        return ResponseEntity.ok("Perintah diterima: Service sedang melakukan restart...");
    }
}