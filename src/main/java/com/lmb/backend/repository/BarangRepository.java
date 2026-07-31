package com.lmb.backend.repository;
import com.lmb.backend.entity.Barang;
import org.springframework.data.jpa.repository.JpaRepository;
public interface BarangRepository extends JpaRepository<Barang, Long> {}