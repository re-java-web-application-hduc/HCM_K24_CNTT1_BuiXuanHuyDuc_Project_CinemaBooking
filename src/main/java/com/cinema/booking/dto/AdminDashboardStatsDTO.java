package com.cinema.booking.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AdminDashboardStatsDTO {
    private BigDecimal totalRevenue;
    private long successBookingCount;
    private List<MonthRevenueDTO> revenueByMonth;
    private List<MovieRevenueDTO> top5Movies;
}
