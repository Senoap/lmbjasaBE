package com.lmb.backend.repository;
import com.lmb.backend.entity.OrderSewaDetail;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
public interface OrderSewaDetailRepository extends JpaRepository<OrderSewaDetail, Long> {
    List<OrderSewaDetail> findByOrderSewaId(Long orderSewaId);
    void deleteByOrderSewaId(Long orderSewaId);
}