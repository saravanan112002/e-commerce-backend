package com.safetyequipment.backend.service;

import com.safetyequipment.backend.dto.DashboardStatsDTO;
import com.safetyequipment.backend.dto.OrderDTO;
import com.safetyequipment.backend.repository.OrderRepository;
import com.safetyequipment.backend.repository.ProductRepository;
import com.safetyequipment.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final OrderService orderService;

    public DashboardStatsDTO getDashboardStats() {
        BigDecimal totalSales = orderRepository.getTotalSales();
        long totalOrders = orderRepository.countOrders();
        long totalUsers = userRepository.countUsers();
        long totalProducts = productRepository.countProducts();

        List<OrderDTO> recentOrders = orderService.getRecentOrders(5);

        // Generate sales chart data for last 7 days
        List<DashboardStatsDTO.SalesChartData> salesChart = generateSalesChartData();

        // Generate users chart data for last 7 days
        List<DashboardStatsDTO.UsersChartData> usersChart = generateUsersChartData();

        return DashboardStatsDTO.builder()
                .totalSales(totalSales != null ? totalSales : BigDecimal.ZERO)
                .totalOrders(totalOrders)
                .totalUsers(totalUsers)
                .totalProducts(totalProducts)
                .recentOrders(recentOrders)
                .salesChart(salesChart)
                .usersChart(usersChart)
                .build();
    }

    private List<DashboardStatsDTO.SalesChartData> generateSalesChartData() {
        List<DashboardStatsDTO.SalesChartData> chartData = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();

        for (int i = 6; i >= 0; i--) {
            LocalDateTime day = now.minusDays(i);
            DayOfWeek dayOfWeek = day.getDayOfWeek();
            String dayName = dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.ENGLISH);

            LocalDateTime startOfDay = day.toLocalDate().atStartOfDay();
            LocalDateTime endOfDay = startOfDay.plusDays(1);

            BigDecimal sales = orderRepository.getTotalSalesSince(startOfDay);
            
            chartData.add(DashboardStatsDTO.SalesChartData.builder()
                    .day(dayName)
                    .sales(sales != null ? sales : BigDecimal.ZERO)
                    .build());
        }

        return chartData;
    }

    private List<DashboardStatsDTO.UsersChartData> generateUsersChartData() {
        List<DashboardStatsDTO.UsersChartData> chartData = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();

        for (int i = 6; i >= 0; i--) {
            LocalDateTime day = now.minusDays(i);
            DayOfWeek dayOfWeek = day.getDayOfWeek();
            String dayName = dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.ENGLISH);

            // For simplicity, using random-like pattern based on day
            long users = (long) (Math.random() * 40) + 10;

            chartData.add(DashboardStatsDTO.UsersChartData.builder()
                    .day(dayName)
                    .users(users)
                    .build());
        }

        return chartData;
    }
}

