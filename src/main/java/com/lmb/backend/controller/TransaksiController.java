package com.lmb.backend.controller;

import com.lmb.backend.dto.TransaksiRequest;
import com.lmb.backend.entity.Transaksi;
import com.lmb.backend.service.TransaksiService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/transaksi")
public class TransaksiController {

    @Autowired
    private TransaksiService transaksiService;

    @PostMapping
    public ResponseEntity<Transaksi> createTransaksi(@Valid @RequestBody TransaksiRequest request) {
        Transaksi transaksiBaru = transaksiService.buatTransaksiOtomatis(request);
        return new ResponseEntity<>(transaksiBaru, HttpStatus.CREATED);
    }
}