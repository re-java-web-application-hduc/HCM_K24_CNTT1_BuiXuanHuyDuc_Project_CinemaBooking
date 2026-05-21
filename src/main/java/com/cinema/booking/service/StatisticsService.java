package com.cinema.booking.service;

import com.cinema.booking.dto.AdminDashboardStatsDTO;
import com.cinema.booking.dto.MonthRevenueDTO;
import com.cinema.booking.dto.MovieRevenueDTO;
import com.cinema.booking.repository.StatisticsRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
public class StatisticsService {

    private final StatisticsRepository statisticsRepository;

    public StatisticsService(StatisticsRepository statisticsRepository) {
        this.statisticsRepository = statisticsRepository;
    }

    @Transactional(readOnly = true)
    public AdminDashboardStatsDTO getAdminDashboardStats() {
        Object[] totals = statisticsRepository.findSuccessTotals();
        BigDecimal totalRevenue = totals[0] != null ? (BigDecimal) totals[0] : BigDecimal.ZERO;
        long count = totals[1] != null ? ((Number) totals[1]).longValue() : 0L;

        List<MonthRevenueDTO> byMonth = new ArrayList<>();
        for (Object[] row : statisticsRepository.findRevenueGroupedByMonth()) {
            int year = ((Number) row[0]).intValue();
            int month = ((Number) row[1]).intValue();
            BigDecimal revenue = row[2] != null ? new BigDecimal(row[2].toString()) : BigDecimal.ZERO;
            byMonth.add(new MonthRevenueDTO(String.format("%02d/%d", month, year), year, month, revenue));
        }

        List<MovieRevenueDTO> top5 = new ArrayList<>();
        for (Object[] row : statisticsRepository.findTop5MovieRevenue()) {
            top5.add(new MovieRevenueDTO((String) row[0],
                    row[1] != null ? new BigDecimal(row[1].toString()) : BigDecimal.ZERO));
        }

        return new AdminDashboardStatsDTO(totalRevenue, count, byMonth, top5);
    }
}
