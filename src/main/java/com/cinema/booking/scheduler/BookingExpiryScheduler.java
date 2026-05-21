package com.cinema.booking.scheduler;

import com.cinema.booking.service.BookingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class BookingExpiryScheduler {

    private static final Logger log = LoggerFactory.getLogger(BookingExpiryScheduler.class);

    private final BookingService bookingService;

    public BookingExpiryScheduler(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @Scheduled(fixedRate = 60_000, initialDelay = 30_000)
    public void expireStalePendingBookings() {
        int expired = bookingService.expireStalePendingBookings();
        if (expired > 0) {
            log.info("Cron: đã hủy {} đơn PENDING quá hạn (EXPIRED).", expired);
        }
    }
}
