package com.lmb.backend.repository;
import com.lmb.backend.entity.Transaksi;
import org.springframework.data.jpa.repository.JpaRepository;
public interface TransaksiRepository extends JpaRepository<Transaksi, Long> {}