package com.cinema.booking.repository;

import com.cinema.booking.entity.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TicketRepository extends JpaRepository<Ticket, Long> {

    @Query("SELECT COUNT(t) > 0 FROM Ticket t WHERE t.showtime.id = :showtimeId AND t.seat.id = :seatId " +
            "AND t.booking.status IN ('SUCCESS', 'PENDING')")
    boolean isSeatTaken(@Param("showtimeId") Long showtimeId, @Param("seatId") Long seatId);

    long countByShowtimeIdAndBookingStatusIn(Long showtimeId, List<String> statuses);

    @Query("SELECT t.seat.id FROM Ticket t WHERE t.showtime.id = :showtimeId " +
            "AND t.booking.status IN ('SUCCESS', 'PENDING')")
    List<Long> findTakenSeatIdsByShowtimeId(@Param("showtimeId") Long showtimeId);

    void deleteByShowtimeIdIn(List<Long> showtimeIds);
}