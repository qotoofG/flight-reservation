package com.flightreservation.dto.request;

import com.flightreservation.enums.FlightClass;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class StartBookingRequestDTO {

  @NotNull @Positive private Long flightId;

  @NotNull private FlightClass flightClass;

  @NotBlank @Email private String contactEmail;

  @NotBlank
  @Pattern(regexp = "^\\+?[0-9 ()-]{7,20}$", message = "invalid phone number")
  private String contactPhoneNumber;

  @NotEmpty
  @Size(max = 10, message = "A booking cannot have more than 10 passengers")
  private List<@Valid PassengerRequestDTO> passengers;
}
