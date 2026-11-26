package com.flightreservation.util;

import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Component
public class BookingUtils {
    private final SecureRandom random = new SecureRandom();

    public String generateBookingReference() {
        String characters = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        StringBuilder reference = new StringBuilder(6);

        for (int i = 0; i < 6; i++) {
            reference.append(characters.charAt(random.nextInt(characters.length())));
        }

        return reference.toString();
    }

    public String generateVerificationCode(){
        int code = random.nextInt(1_000_000);
        return String.format("%06d", code);
    }

    public Instant calculateVerificationExpiration(int validityMinutes) {
        return Instant.now().plus(validityMinutes, ChronoUnit.MINUTES);
    }

}
