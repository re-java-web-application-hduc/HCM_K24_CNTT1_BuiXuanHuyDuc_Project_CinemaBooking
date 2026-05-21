package com.cinema.booking.controller;

import com.cinema.booking.dto.BookingRequestDTO;
import com.cinema.booking.dto.SeatAvailabilityDTO;
import com.cinema.booking.entity.Seat;
import com.cinema.booking.entity.Showtime;
import com.cinema.booking.entity.User;
import com.cinema.booking.repository.SeatRepository;
import com.cinema.booking.repository.TicketRepository;
import com.cinema.booking.repository.UserRepository;
import com.cinema.booking.service.BookingService;
import com.cinema.booking.service.ShowtimeService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/booking")
public class BookingController {

    private final BookingService bookingService;
    private final ShowtimeService showtimeService;
    private final SeatRepository seatRepository;
    private final TicketRepository ticketRepository;
    private final UserRepository userRepository;

    public BookingController(BookingService bookingService, ShowtimeService showtimeService,
                             SeatRepository seatRepository, TicketRepository ticketRepository,
                             UserRepository userRepository) {
        this.bookingService = bookingService;
        this.showtimeService = showtimeService;
        this.seatRepository = seatRepository;
        this.ticketRepository = ticketRepository;
        this.userRepository = userRepository;
    }

    @GetMapping("/view")
    public String bookingPage(@RequestParam(required = false) Long showtimeId, Model model) {
        model.addAttribute("currentUserId", currentUserId());
        if (showtimeId != null) {
            Showtime st = showtimeService.getShowtimeById(showtimeId);
            model.addAttribute("showtime", st);
            model.addAttribute("movieTitle", st.getMovie().getTitle());
            model.addAttribute("showtimeId", st.getId());
        }
        return "booking-ticket";
    }

    @GetMapping("/history")
    public String history(Model model) {
        Long userId = currentUserId();
        if (userId == null) return "redirect:/login";
        model.addAttribute("bookings", bookingService.getHistoryForUser(userId));
        return "booking-history";
    }

    @GetMapping("/seats")
    @ResponseBody
    public List<SeatAvailabilityDTO> seats(@RequestParam Long showtimeId) {
        Showtime st = showtimeService.getShowtimeById(showtimeId);
        Set<Long> taken = new HashSet<>(ticketRepository.findTakenSeatIdsByShowtimeId(showtimeId));
        return seatRepository.findByRoomIdOrderBySeatNameAsc(st.getRoom().getId()).stream()
                .map(s -> new SeatAvailabilityDTO(s.getId(), s.getSeatName(), taken.contains(s.getId())))
                .collect(Collectors.toList());
    }

    @PostMapping("/create")
    @ResponseBody
    public ResponseEntity<?> create(@Valid @RequestBody BookingRequestDTO dto) {
        try {
            Long uid = currentUserId();
            if (uid == null) return ResponseEntity.status(401).body("Vui lòng đăng nhập.");
            return ResponseEntity.ok(bookingService.processBooking(dto, uid));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/cancel/{id}")
    @ResponseBody
    public ResponseEntity<?> cancel(@PathVariable Long id) {
        try {
            Long uid = currentUserId();
            if (uid == null) return ResponseEntity.status(401).body("Vui lòng đăng nhập.");
            bookingService.cancelBooking(id, uid);
            return ResponseEntity.ok("Đã hủy vé.");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    private Long currentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal())) {
            return null;
        }
        return userRepository.findByUsername(auth.getName()).map(User::getId).orElse(null);
    }
}
