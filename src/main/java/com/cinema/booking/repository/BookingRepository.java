package com.cinema.booking.repository;

import com.cinema.booking.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    @Query("SELECT DISTINCT b FROM Booking b " +
            "JOIN FETCH b.tickets t " +
            "JOIN FETCH t.showtime s " +
            "JOIN FETCH s.movie " +
            "JOIN FETCH t.seat " +
            "JOIN FETCH s.room " +
            "WHERE b.user.id = :userId ORDER BY b.bookingDate DESC")
    List<Booking> findBookingHistoryByUserId(Long userId);

    @Query("SELECT DISTINCT b FROM Booking b " +
            "LEFT JOIN FETCH b.user u " +
            "JOIN FETCH b.tickets t " +
            "JOIN FETCH t.showtime s " +
            "JOIN FETCH s.movie " +
            "JOIN FETCH s.room " +
            "JOIN FETCH t.seat " +
            "WHERE b.id = :id")
    java.util.Optional<Booking> findByIdWithDetails(Long id);

    @Query("SELECT m.title, SUM(b.totalPrice) FROM Booking b " +
            "JOIN b.tickets t JOIN t.showtime s JOIN s.movie m " +
            "WHERE b.status = 'SUCCESS' " +
            "GROUP BY m.title ORDER BY SUM(b.totalPrice) DESC")
    List<Object[]> getTopMovieRevenue();

    @Query("""
            SELECT DISTINCT b FROM Booking b
            JOIN FETCH b.tickets t
            JOIN FETCH t.showtime s
            WHERE b.status = 'PENDING' AND b.bookingDate < :cutoff
            """)
    List<Booking> findStalePendingWithTickets(@Param("cutoff") LocalDateTime cutoff);
}