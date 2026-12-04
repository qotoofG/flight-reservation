package com.flightreservation.dto.response;


import lombok.AllArgsConstructor;
import lombok.Getter;
import java.time.LocalDate;

@Getter
@AllArgsConstructor
public class PassengerResponseDTO {

    private Long passengerId;

    private String firstName;

    private String lastName;

    private LocalDate dateOfBirth;

    private String passportNumber;
}
