package com.flightreservation.dto.response;

import com.flightreservation.enums.FlightStatus;
import java.math.BigDecimal;
import java.time.ZonedDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@AllArgsConstructor
@Builder
public class FlightDetailsResponseDTO {
  private Long flightId;
  private String flightNumber;
  private String airline;
  private String departureAirportCode;
  private String arrivalAirportCode;
  private ZonedDateTime departureDateTime;
  private ZonedDateTime arrivalDateTime;
  private BigDecimal effectiveBasePrice;
  private int capacity;
  private int availableSeats;
  private FlightStatus flightStatus;
}
