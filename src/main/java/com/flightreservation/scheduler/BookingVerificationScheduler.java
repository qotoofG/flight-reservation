package com.flightreservation.scheduler;

import com.flightreservation.service.BookingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class BookingVerificationScheduler {
    private final BookingService bookingService;

    @Scheduled(fixedDelayString = "${booking.cleanup.interval-ms:60000}")
    public void cleanupExpiredBookings() {
        List<Long> ids = bookingService.findExpiredBookingIds();
        for (Long id : ids){
            try {
                bookingService.expireBooking(id);
            }catch (Exception e){
                log.error("Failed to expire booking with id {}", id, e);
            }
        }
    }
}
