package com.lmb.backend.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class DashboardResponse {
    private BigDecimal totalPendapatan;
    private long totalOrderAktif;
    private long totalBarang;
    private long totalPelanggan;
}