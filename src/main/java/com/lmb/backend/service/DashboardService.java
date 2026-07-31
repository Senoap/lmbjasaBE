package com.lmb.backend.service;

import com.lmb.backend.dto.DashboardResponse;
import com.lmb.backend.entity.OrderSewa;
import com.lmb.backend.repository.BarangRepository;
import com.lmb.backend.repository.OrderSewaRepository;
import com.lmb.backend.repository.PelangganRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class DashboardService {

    @Autowired
    private OrderSewaRepository orderSewaRepository;

    @Autowired
    private BarangRepository barangRepository;

    @Autowired
    private PelangganRepository pelangganRepository;

    public DashboardResponse getDashboardSummary() {
        List<OrderSewa> allOrders = orderSewaRepository.findAll();

        // Hitung total pendapatan dari seluruh order yang masuk
        BigDecimal totalPendapatan = allOrders.stream()
                .map(OrderSewa::getTotalNominal)
                .filter(nominal -> nominal != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Hitung order aktif (misal status selain selesai/batal, atau hitung total order berjalan)
        long totalOrderAktif = allOrders.size();

        // Hitung total master barang & pelanggan
        long totalBarang = barangRepository.count();
        long totalPelanggan = pelangganRepository.count();

        DashboardResponse response = new DashboardResponse();
        response.setTotalPendapatan(totalPendapatan);
        response.setTotalOrderAktif(totalOrderAktif);
        response.setTotalBarang(totalBarang);
        response.setTotalPelanggan(totalPelanggan);

        return response;
    }
}