package com.flightreservation.listener;

import com.flightreservation.event.VerificationCodeRequestedEvent;
import com.flightreservation.service.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
@Slf4j
public class VerificationEmailListener {

    private final EmailService emailService;

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleVerificationCodeRequested(VerificationCodeRequestedEvent event){
        try {
            emailService.sendBookingVerificationEmail(
                    event.recipient(),
                    event.bookingReference(),
                    event.verificationCode(),
                    event.validityMinutes()
            );
        } catch (Exception e) {
            log.error("Failed to send verification email for booking {}",
                    event.bookingReference(),
                    e);
        }
    }
}
