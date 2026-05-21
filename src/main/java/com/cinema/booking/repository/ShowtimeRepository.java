package com.cinema.booking.repository;

import com.cinema.booking.entity.Showtime;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface ShowtimeRepository extends JpaRepository<Showtime, Long> {

    @Query("SELECT s FROM Showtime s JOIN FETCH s.movie JOIN FETCH s.room WHERE s.id = :id")
    Optional<Showtime> findByIdWithMovieAndRoom(@Param("id") Long id);

    @Query("SELECT COUNT(s) FROM Showtime s WHERE s.room.id = :roomId " +
            "AND s.status <> 'HIDDEN' " +
            "AND ((:startTime BETWEEN s.startTime AND s.endTime) " +
            "OR (:endTime BETWEEN s.startTime AND s.endTime) " +
            "OR (s.startTime BETWEEN :startTime AND :endTime))")
    long countConflictingShowtimes(@Param("roomId") Long roomId,
                                   @Param("startTime") LocalDateTime startTime,
                                   @Param("endTime") LocalDateTime endTime);

    @Query("SELECT s FROM Showtime s WHERE s.startTime > :now AND s.status <> 'HIDDEN'")
    java.util.List<Showtime> findActiveShowtimesAfter(@Param("now") LocalDateTime now);

    @Query("SELECT s FROM Showtime s WHERE s.movie.id = :movieId AND s.startTime > :now AND s.status <> 'HIDDEN' ORDER BY s.startTime")
    java.util.List<Showtime> findActiveShowtimesByMovieId(@Param("movieId") Long movieId, @Param("now") LocalDateTime now);

    long countByMovieId(Long movieId);

    java.util.List<Showtime> findByMovieId(Long movieId);

    @Query("SELECT s FROM Showtime s JOIN FETCH s.movie JOIN FETCH s.room ORDER BY s.startTime")
    java.util.List<Showtime> findAllWithMovieAndRoom();
}