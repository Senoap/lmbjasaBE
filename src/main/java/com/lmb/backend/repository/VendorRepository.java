package com.lmb.backend.repository;
import com.lmb.backend.entity.Vendor;
import org.springframework.data.jpa.repository.JpaRepository;
public interface VendorRepository extends JpaRepository<Vendor, Long> {}