package com.flightreservation.dto.response;

import com.flightreservation.enums.FlightStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@AllArgsConstructor
@Builder
public class CancelFlightResponseDTO {
    private Long flightId;
    private FlightStatus flightStatus;
    private int cancelledBookings;
    private String message;

}
