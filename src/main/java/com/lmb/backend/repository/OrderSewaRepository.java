package com.lmb.backend.repository;

import com.lmb.backend.entity.OrderSewa;
import com.lmb.backend.enums.StatusOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface OrderSewaRepository extends JpaRepository<OrderSewa, Long> {

    // 👇 Tambahkan JOIN FETCH agar details dan barang ikut terpanggil (tidak null)
    @Query("SELECT o FROM OrderSewa o LEFT JOIN FETCH o.orderSewaDetails d LEFT JOIN FETCH d.barang WHERE o.statusOrder = :statusOrder")
    List<OrderSewa> findByStatusOrderWithDetails(@Param("statusOrder") StatusOrder statusOrder);
}