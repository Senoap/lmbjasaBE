package com.lmb.backend.repository;

import com.lmb.backend.entity.OrderSewa;
import com.lmb.backend.enums.StatusOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface OrderSewaRepository extends JpaRepository<OrderSewa, Long> {
    List<OrderSewa> findByStatusOrder(StatusOrder statusOrder);
}