package com.cinema.booking.service;

import com.cinema.booking.entity.Movie;
import com.cinema.booking.entity.Showtime;
import com.cinema.booking.repository.MovieRepository;
import com.cinema.booking.repository.ShowtimeRepository;
import com.cinema.booking.repository.TicketRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class MovieService {

    private final MovieRepository movieRepository;
    private final ShowtimeRepository showtimeRepository;
    private final TicketRepository ticketRepository;

    public MovieService(MovieRepository movieRepository, ShowtimeRepository showtimeRepository,
                        TicketRepository ticketRepository) {
        this.movieRepository = movieRepository;
        this.showtimeRepository = showtimeRepository;
        this.ticketRepository = ticketRepository;
    }

    @Transactional(readOnly = true)
    public List<Movie> getAllMovies() {
        return movieRepository.findAllWithGenres();
    }

    @Transactional(readOnly = true)
    public Movie getMovieById(Long id) {
        return movieRepository.findByIdWithGenres(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy phim."));
    }

    public Movie createMovie(Movie movie) {
        return movieRepository.save(movie);
    }

    @Transactional
    public Movie updateMovie(Long id, Movie updated) {
        Movie movie = getMovieById(id);
        movie.setTitle(updated.getTitle());
        movie.setDuration(updated.getDuration());
        movie.setDescription(updated.getDescription());
        movie.setPoster(updated.getPoster());
        return movieRepository.save(movie);
    }

    @Transactional
    public void deleteMovie(Long id) {
        Movie movie = getMovieById(id);
        try {
            if (movie.getGenres() != null) {
                movie.getGenres().clear();
                movieRepository.save(movie);
            }
            List<Showtime> showtimes = showtimeRepository.findByMovieId(id);
            if (!showtimes.isEmpty()) {
                List<Long> showtimeIds = showtimes.stream().map(Showtime::getId).collect(Collectors.toList());
                ticketRepository.deleteByShowtimeIdIn(showtimeIds);
                showtimeRepository.deleteAll(showtimes);
            }
            movieRepository.delete(movie);
        } catch (Exception e) {
            throw new RuntimeException("Không xóa được phim: " + e.getMessage());
        }
    }
}
