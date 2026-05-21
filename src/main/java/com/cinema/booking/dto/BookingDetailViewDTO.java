package com.cinema.booking.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BookingDetailViewDTO {
    private Long bookingId;
    private String customerName;
    private String customerUsername;
    private String movieTitle;
    private LocalDateTime showtimeStart;
    private String roomName;
    private String seatNames;
    private BigDecimal totalPrice;
    private String status;
    private LocalDateTime bookingDate;
    private boolean canConfirmPayment;
}
