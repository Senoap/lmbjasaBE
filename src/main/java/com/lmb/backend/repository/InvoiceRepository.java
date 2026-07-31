package com.lmb.backend.repository;
import com.lmb.backend.entity.Invoice;

import org.springframework.data.jpa.repository.JpaRepository;
public interface InvoiceRepository extends JpaRepository<Invoice, Long> {
    boolean existsByOrderSewaId(Long orderSewaId);
}