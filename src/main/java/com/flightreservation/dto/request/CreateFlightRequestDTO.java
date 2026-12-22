package com.flightreservation.dto.request;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.ZonedDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class CreateFlightRequestDTO {
  @NotBlank private String flightNumber;

  @NotBlank private String airline;

  @NotBlank
  @Pattern(regexp = "^[A-Za-z]{3}$", message = "must be a 3-letter airport code")
  private String departureAirportCode;

  @NotBlank
  @Pattern(regexp = "^[A-Za-z]{3}$", message = "must be a 3-letter airport code")
  private String arrivalAirportCode;

  @NotNull private ZonedDateTime departureDateTime;

  @NotNull private ZonedDateTime arrivalDateTime;

  @NotNull
  @Positive
  @Digits(integer = 8, fraction = 2)
  private BigDecimal basePrice;

  @Positive private int capacity;
}
