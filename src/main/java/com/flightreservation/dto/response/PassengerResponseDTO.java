package com.flightreservation.dto.response;

import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class PassengerResponseDTO {

  private Long passengerId;

  private String firstName;

  private String lastName;

  private LocalDate dateOfBirth;

  private String passportNumber;
}
