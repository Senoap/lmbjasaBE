package com.lmb.backend.repository;

import com.lmb.backend.entity.Invoice;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface InvoiceRepository extends JpaRepository<Invoice, Long> {
    Optional<Invoice> findByOrderSewaId(Long orderSewaId);

    boolean existsByOrderSewaId(Long orderSewaId);
}