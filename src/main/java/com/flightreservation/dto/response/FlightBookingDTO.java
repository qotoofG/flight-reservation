package com.flightreservation.dto.response;

import com.flightreservation.enums.FlightStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.ZonedDateTime;

@Getter
@AllArgsConstructor
@Builder
public class FlightBookingDTO {
    private Long flightId;
    private String flightNumber;
    private String airline;
    private String departureAirportCode;
    private String arrivalAirportCode;
    private ZonedDateTime departureDateTime;
    private ZonedDateTime arrivalDateTime;
    private FlightStatus flightStatus;
}
