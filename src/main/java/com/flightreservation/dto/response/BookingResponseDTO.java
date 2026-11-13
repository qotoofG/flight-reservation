package com.flightreservation.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.flightreservation.enums.BookingStatus;
import com.flightreservation.enums.FlightClass;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Builder
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class BookingResponseDTO {
    private String bookingReference;
    private BookingStatus bookingStatus;
    private String contactEmail;
    private String contactPhone;
    private FlightClass flightClass;
    private BigDecimal totalPrice;
    private List<PassengerResponseDTO> passengers;
    private FlightBookingDTO flight;
   // private String message;
}
