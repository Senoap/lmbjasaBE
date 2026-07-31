package com.lmb.backend.repository;
import com.lmb.backend.entity.Pelanggan;

import org.springframework.data.jpa.repository.JpaRepository;
public interface PelangganRepository extends JpaRepository<Pelanggan, Long> {}