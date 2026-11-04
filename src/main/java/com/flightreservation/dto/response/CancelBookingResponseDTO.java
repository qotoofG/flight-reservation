package com.flightreservation.dto.response;

import com.flightreservation.enums.BookingStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class CancelBookingResponseDTO {
    private boolean refundEligible;
    private String bookingReference;
    private BookingStatus bookingStatus;
    private String message;
}
