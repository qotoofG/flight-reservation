package com.flightreservation.dto.request;

import com.flightreservation.enums.FlightStatus;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.ZonedDateTime;

@Getter
@Setter
@NoArgsConstructor
public class UpdateFlightRequestDTO {

    private ZonedDateTime departureDateTime;

    private ZonedDateTime arrivalDateTime;

    @Positive
    @Digits(integer = 8, fraction = 2)
    private BigDecimal basePrice;

    private FlightStatus flightStatus;
}
