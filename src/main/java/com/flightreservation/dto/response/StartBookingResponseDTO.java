package com.flightreservation.dto.response;

import com.flightreservation.enums.BookingStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.Instant;

@Getter
@AllArgsConstructor
public class StartBookingResponseDTO {
    private String bookingReference;
    private BookingStatus bookingStatus;
    private BigDecimal totalPrice;
    private Instant expiresAt;
    private String message;
}
