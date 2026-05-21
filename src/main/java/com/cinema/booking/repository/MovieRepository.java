package com.cinema.booking.repository;

import com.cinema.booking.entity.Movie;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MovieRepository extends JpaRepository<Movie, Long> {

    @EntityGraph(attributePaths = "genres")
    @Query("SELECT m FROM Movie m")
    List<Movie> findAllWithGenres();

    @EntityGraph(attributePaths = "genres")
    @Query("SELECT m FROM Movie m WHERE m.id = :id")
    Optional<Movie> findByIdWithGenres(@Param("id") Long id);

}