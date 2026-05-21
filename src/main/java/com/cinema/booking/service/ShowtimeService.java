package com.cinema.booking.service;

import com.cinema.booking.dto.ShowtimeRequestDTO;
import com.cinema.booking.entity.Movie;
import com.cinema.booking.entity.Room;
import com.cinema.booking.entity.Showtime;
import com.cinema.booking.repository.MovieRepository;
import com.cinema.booking.repository.RoomRepository;
import com.cinema.booking.repository.ShowtimeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ShowtimeService {

    private final ShowtimeRepository showtimeRepository;
    private final MovieRepository movieRepository;
    private final RoomRepository roomRepository;

    public ShowtimeService(ShowtimeRepository showtimeRepository, MovieRepository movieRepository,
                           RoomRepository roomRepository) {
        this.showtimeRepository = showtimeRepository;
        this.movieRepository = movieRepository;
        this.roomRepository = roomRepository;
    }

    @Transactional
    public Showtime createShowtime(ShowtimeRequestDTO dto) {
        Movie movie = movieRepository.findById(dto.getMovieId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy phim."));
        Room room = roomRepository.findById(dto.getRoomId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy phòng."));
        LocalDateTime end = dto.getStartTime().plusMinutes(movie.getDuration() + 15);
        if (showtimeRepository.countConflictingShowtimes(room.getId(), dto.getStartTime(), end) > 0) {
            throw new RuntimeException("Xung đột lịch chiếu trong phòng này.");
        }
        Showtime st = new Showtime();
        st.setMovie(movie);
        st.setRoom(room);
        st.setStartTime(dto.getStartTime());
        st.setEndTime(end);
        st.setStatus("ACTIVE");
        return showtimeRepository.save(st);
    }

    public Showtime getShowtimeById(Long id) {
        return showtimeRepository.findByIdWithMovieAndRoom(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy suất chiếu."));
    }

    public List<Showtime> getActiveShowtimesByMovieId(Long movieId) {
        return showtimeRepository.findActiveShowtimesByMovieId(movieId, LocalDateTime.now());
    }
}
