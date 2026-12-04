package com.flightreservation.event;

public record VerificationCodeRequestedEvent(
        String recipient,
        String bookingReference,
        String verificationCode,
        Integer validityMinutes
) {
}
