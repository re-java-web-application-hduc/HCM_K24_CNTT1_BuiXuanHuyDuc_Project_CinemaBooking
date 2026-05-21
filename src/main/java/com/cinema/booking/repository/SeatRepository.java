package com.cinema.booking.repository;

import com.cinema.booking.entity.Seat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SeatRepository extends JpaRepository<Seat, Long> {

    java.util.List<Seat> findByRoomIdOrderBySeatNameAsc(Long roomId);

    long countByRoomId(Long roomId);

    boolean existsByRoomIdAndSeatName(Long roomId, String seatName);
}
