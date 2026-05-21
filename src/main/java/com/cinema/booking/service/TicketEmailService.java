package com.cinema.booking.service;

import com.cinema.booking.entity.Booking;
import com.cinema.booking.entity.Showtime;
import com.cinema.booking.entity.UserProfile;
import com.cinema.booking.repository.BookingRepository;
import com.cinema.booking.repository.UserProfileRepository;
import com.cinema.booking.support.QrCodeHelper;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;
import java.util.stream.Collectors;

@Service
public class TicketEmailService {

    private static final Logger log = LoggerFactory.getLogger(TicketEmailService.class);
    private static final DateTimeFormatter DT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final JavaMailSender mailSender;
    private final BookingRepository bookingRepository;
    private final UserProfileRepository userProfileRepository;

    @Value("${app.mail.enabled:false}")
    private boolean mailEnabled;

    @Value("${app.mail.from:Smart Cinema <noreply@smartcinema.local>}")
    private String mailFrom;

    public TicketEmailService(JavaMailSender mailSender, BookingRepository bookingRepository,
                            UserProfileRepository userProfileRepository) {
        this.mailSender = mailSender;
        this.bookingRepository = bookingRepository;
        this.userProfileRepository = userProfileRepository;
    }

    @Async("mailTaskExecutor")
    public void sendTicketQrEmailAsync(Long bookingId) {
        try {
            Booking booking = bookingRepository.findByIdWithDetails(bookingId).orElse(null);
            if (booking == null || !"SUCCESS".equals(booking.getStatus())
                    || booking.getTickets() == null || booking.getTickets().isEmpty()) {
                return;
            }
            String recipient = resolveEmail(booking);
            if (recipient == null || recipient.isBlank()) {
                log.warn("Bỏ qua email vé #{}: khách chưa có email trong hồ sơ.", bookingId);
                return;
            }
            Showtime st = booking.getTickets().get(0).getShowtime();
            String seats = booking.getTickets().stream().map(t -> t.getSeat().getSeatName())
                    .collect(Collectors.joining(", "));
            String qrPayload = "CINEMA|booking=" + booking.getId()
                    + "|movie=" + st.getMovie().getTitle()
                    + "|time=" + st.getStartTime()
                    + "|seats=" + seats;
            byte[] qrPng = QrCodeHelper.toPngBytes(qrPayload, 280);

            String body = """
                    Xin chào,
                    
                    Đơn đặt vé #%d đã thanh toán thành công.
                    Phim: %s
                    Suất: %s — Phòng %s
                    Ghế: %s
                    Tổng: %s VNĐ
                    
                    Đính kèm mã QR vé. Vui lòng xuất trình tại quầy.
                    """.formatted(
                    booking.getId(),
                    st.getMovie().getTitle(),
                    DT.format(st.getStartTime()),
                    st.getRoom().getRoomName(),
                    seats,
                    booking.getTotalPrice().toPlainString());

            if (!mailEnabled) {
                log.info("[Demo mail OFF] Gửi vé #{} tới {} — QR {} bytes. Bật app.mail.enabled=true để gửi thật.",
                        bookingId, recipient, qrPng.length);
                return;
            }

            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom(mailFrom);
            helper.setTo(recipient);
            helper.setSubject("Smart Cinema — Vé #" + booking.getId());
            helper.setText(body, false);
            helper.addAttachment("ve-" + booking.getId() + "-qr.png",
                    new ByteArrayResource(qrPng), "image/png");
            mailSender.send(message);
            log.info("Đã gửi email vé QR cho đơn #{} tới {}", bookingId, recipient);
        } catch (Exception e) {
            log.error("Lỗi gửi email vé #{}: {}", bookingId, e.getMessage());
        }
    }

    private String resolveEmail(Booking booking) {
        if (booking.getUser() == null) {
            return null;
        }
        return userProfileRepository.findByUserUsername(booking.getUser().getUsername())
                .map(UserProfile::getEmail)
                .filter(e -> e != null && !e.isBlank())
                .orElse(null);
    }
}
