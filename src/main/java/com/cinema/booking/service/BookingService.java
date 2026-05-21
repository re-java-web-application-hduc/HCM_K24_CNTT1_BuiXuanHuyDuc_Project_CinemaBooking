package com.cinema.booking.service;

import com.cinema.booking.dto.BookingDetailViewDTO;
import com.cinema.booking.dto.BookingHistoryViewDTO;
import com.cinema.booking.dto.BookingRequestDTO;
import com.cinema.booking.entity.*;
import com.cinema.booking.repository.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final TicketRepository ticketRepository;
    private final ShowtimeRepository showtimeRepository;
    private final SeatRepository seatRepository;
    private final UserRepository userRepository;
    private final UserProfileRepository userProfileRepository;
    private final TicketEmailService ticketEmailService;

    @Value("${app.booking.pending-timeout-minutes:15}")
    private int pendingTimeoutMinutes;

    public BookingService(BookingRepository bookingRepository, TicketRepository ticketRepository,
                          ShowtimeRepository showtimeRepository, SeatRepository seatRepository,
                          UserRepository userRepository, UserProfileRepository userProfileRepository,
                          TicketEmailService ticketEmailService) {
        this.bookingRepository = bookingRepository;
        this.ticketRepository = ticketRepository;
        this.showtimeRepository = showtimeRepository;
        this.seatRepository = seatRepository;
        this.userRepository = userRepository;
        this.userProfileRepository = userProfileRepository;
        this.ticketEmailService = ticketEmailService;
    }

    @Transactional(rollbackFor = Exception.class)
    public Booking processBooking(BookingRequestDTO dto, Long userId) {
        Showtime showtime = showtimeRepository.findById(dto.getShowtimeId())
                .orElseThrow(() -> new RuntimeException("Suất chiếu không tồn tại."));
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Tài khoản không hợp lệ."));
        for (Long seatId : dto.getSeatIds()) {
            if (ticketRepository.isSeatTaken(showtime.getId(), seatId)) {
                throw new RuntimeException("Ghế bạn chọn đã có người đặt!");
            }
        }
        BigDecimal price = new BigDecimal("80000");
        Booking booking = new Booking();
        booking.setUser(user);
        booking.setTotalPrice(price.multiply(BigDecimal.valueOf(dto.getSeatIds().size())));
        booking.setStatus("PENDING");
        booking = bookingRepository.save(booking);
        for (Long seatId : dto.getSeatIds()) {
            Ticket ticket = new Ticket();
            ticket.setBooking(booking);
            ticket.setShowtime(showtime);
            ticket.setSeat(seatRepository.findById(seatId).orElseThrow());
            ticket.setPrice(price);
            ticketRepository.save(ticket);
        }
        if (ticketRepository.countByShowtimeIdAndBookingStatusIn(showtime.getId(), List.of("SUCCESS", "PENDING"))
                >= showtime.getRoom().getTotalSeats()) {
            showtime.setStatus("SOLD_OUT");
            showtimeRepository.save(showtime);
        }
        return booking;
    }

    @Transactional(readOnly = true)
    public List<BookingHistoryViewDTO> getHistoryForUser(Long userId) {
        List<BookingHistoryViewDTO> result = new ArrayList<>();
        for (Booking b : bookingRepository.findBookingHistoryByUserId(userId)) {
            if (b.getTickets() == null || b.getTickets().isEmpty()) continue;
            Showtime st = b.getTickets().get(0).getShowtime();
            String seats = b.getTickets().stream().map(t -> t.getSeat().getSeatName()).collect(Collectors.joining(", "));
            boolean canCancel = ("SUCCESS".equals(b.getStatus()) || "PENDING".equals(b.getStatus()))
                    && LocalDateTime.now().isBefore(st.getStartTime().minusHours(24));
            result.add(new BookingHistoryViewDTO(b.getId(), st.getMovie().getTitle(), st.getStartTime(),
                    st.getRoom().getRoomName(), seats, b.getTotalPrice(), b.getStatus(), b.getBookingDate(), canCancel));
        }
        return result;
    }

    @Transactional
    public void cancelBooking(Long bookingId, Long userId) {
        Booking booking = bookingRepository.findByIdWithDetails(bookingId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy đơn."));
        if (booking.getUser() == null || !booking.getUser().getId().equals(userId)) {
            throw new RuntimeException("Không có quyền hủy đơn này.");
        }
        if ("CANCELLED".equals(booking.getStatus())) {
            throw new RuntimeException("Đơn đã hủy trước đó.");
        }
        Showtime st = booking.getTickets().get(0).getShowtime();
        if (LocalDateTime.now().isAfter(st.getStartTime().minusHours(24))) {
            throw new RuntimeException("Chỉ hủy được trước giờ chiếu 24 tiếng.");
        }
        booking.setStatus("CANCELLED");
        bookingRepository.save(booking);
        if ("SOLD_OUT".equals(st.getStatus())) {
            st.setStatus("ACTIVE");
            showtimeRepository.save(st);
        }
    }

    @Transactional(readOnly = true)
    public BookingDetailViewDTO getBookingDetail(Long bookingId) {
        Booking booking = bookingRepository.findByIdWithDetails(bookingId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy đơn #" + bookingId + "."));
        if (booking.getTickets() == null || booking.getTickets().isEmpty()) {
            throw new RuntimeException("Đơn không có vé.");
        }
        Showtime st = booking.getTickets().get(0).getShowtime();
        String seats = booking.getTickets().stream()
                .map(t -> t.getSeat().getSeatName())
                .collect(Collectors.joining(", "));
        String username = booking.getUser() != null ? booking.getUser().getUsername() : "—";
        String customerName = username;
        if (booking.getUser() != null) {
            customerName = userProfileRepository.findByUserUsername(username)
                    .map(UserProfile::getFullName)
                    .filter(n -> n != null && !n.isBlank())
                    .orElse(username);
        }
        return new BookingDetailViewDTO(
                booking.getId(),
                customerName,
                username,
                st.getMovie().getTitle(),
                st.getStartTime(),
                st.getRoom().getRoomName(),
                seats,
                booking.getTotalPrice(),
                booking.getStatus(),
                booking.getBookingDate(),
                "PENDING".equals(booking.getStatus())
        );
    }

    @Transactional
    public void confirmPayment(Long bookingId) {
        Booking booking = bookingRepository.findByIdWithDetails(bookingId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy đơn."));
        if (!"PENDING".equals(booking.getStatus())) {
            throw new RuntimeException("Chỉ xác nhận được đơn đang chờ thanh toán (PENDING).");
        }
        booking.setStatus("SUCCESS");
        bookingRepository.save(booking);
        Showtime st = booking.getTickets().get(0).getShowtime();
        if (ticketRepository.countByShowtimeIdAndBookingStatusIn(st.getId(), List.of("SUCCESS", "PENDING"))
                >= st.getRoom().getTotalSeats()) {
            st.setStatus("SOLD_OUT");
            showtimeRepository.save(st);
        }
        ticketEmailService.sendTicketQrEmailAsync(bookingId);
    }

    @Transactional
    public int expireStalePendingBookings() {
        LocalDateTime cutoff = LocalDateTime.now().minusMinutes(pendingTimeoutMinutes);
        List<Booking> stale = bookingRepository.findStalePendingWithTickets(cutoff);
        for (Booking booking : stale) {
            booking.setStatus("EXPIRED");
            bookingRepository.save(booking);
            Set<Long> showtimeIds = new HashSet<>();
            for (Ticket t : booking.getTickets()) {
                showtimeIds.add(t.getShowtime().getId());
            }
            for (Long showtimeId : showtimeIds) {
                showtimeRepository.findById(showtimeId).ifPresent(st -> {
                    if ("SOLD_OUT".equals(st.getStatus())) {
                        long taken = ticketRepository.countByShowtimeIdAndBookingStatusIn(
                                showtimeId, List.of("SUCCESS", "PENDING"));
                        if (taken < st.getRoom().getTotalSeats()) {
                            st.setStatus("ACTIVE");
                            showtimeRepository.save(st);
                        }
                    }
                });
            }
        }
        return stale.size();
    }
}
