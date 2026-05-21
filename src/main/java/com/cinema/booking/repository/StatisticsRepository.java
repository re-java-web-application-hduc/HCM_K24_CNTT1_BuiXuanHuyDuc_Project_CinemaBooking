package com.cinema.booking.repository;

import com.cinema.booking.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StatisticsRepository extends JpaRepository<Booking, Long> {

    @Query(value = """
            SELECT YEAR(b.booking_date), MONTH(b.booking_date), SUM(b.total_price)
            FROM bookings b
            WHERE b.status = 'SUCCESS'
            GROUP BY YEAR(b.booking_date), MONTH(b.booking_date)
            ORDER BY YEAR(b.booking_date), MONTH(b.booking_date)
            """, nativeQuery = true)
    List<Object[]> findRevenueGroupedByMonth();

    @Query(value = """
            SELECT m.title, SUM(b.total_price)
            FROM bookings b
            INNER JOIN tickets t ON t.booking_id = b.id
            INNER JOIN showtimes s ON s.id = t.showtime_id
            INNER JOIN movies m ON m.id = s.movie_id
            WHERE b.status = 'SUCCESS'
            GROUP BY m.id, m.title
            HAVING SUM(b.total_price) > 0
            ORDER BY SUM(b.total_price) DESC
            LIMIT 5
            """, nativeQuery = true)
    List<Object[]> findTop5MovieRevenue();

    @Query("""
            SELECT COALESCE(SUM(b.totalPrice), 0), COUNT(b)
            FROM Booking b
            WHERE b.status = 'SUCCESS'
            """)
    Object[] findSuccessTotals();
}
