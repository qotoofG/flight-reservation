package com.flightreservation.dto.request;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.time.ZonedDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class UpdateFlightRequestDTO {

  private ZonedDateTime departureDateTime;

  private ZonedDateTime arrivalDateTime;

  @Positive
  @Digits(integer = 8, fraction = 2)
  private BigDecimal basePrice;
}
