package com.safetyequipment.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardStatsDTO {

    private BigDecimal totalSales;
    private Long totalOrders;
    private Long totalUsers;
    private Long totalProducts;
    private List<OrderDTO> recentOrders;
    private List<SalesChartData> salesChart;
    private List<UsersChartData> usersChart;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SalesChartData {
        private String day;
        private BigDecimal sales;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UsersChartData {
        private String day;
        private Long users;
    }
}

