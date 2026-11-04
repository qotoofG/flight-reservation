package com.flightreservation.dto.response;

import com.flightreservation.enums.BookingStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.Instant;

@Getter
@AllArgsConstructor
public class StartBookingResponseDTO {
    private String bookingReference;
    private BookingStatus bookingStatus;
    private Instant expiresAt;
    private String message;
}
