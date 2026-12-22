package com.flightreservation.dto.response;

import com.flightreservation.enums.BookingStatus;
import java.math.BigDecimal;
import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class StartBookingResponseDTO {
  private String bookingReference;
  private BookingStatus bookingStatus;
  private BigDecimal totalPrice;
  private Instant expiresAt;
  private String message;
}
