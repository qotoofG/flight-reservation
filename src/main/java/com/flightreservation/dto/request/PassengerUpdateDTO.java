package com.flightreservation.dto.request;


import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
public class PassengerUpdateDTO {

    @NotNull
    private Long passengerId;

    @Pattern(regexp = ".*\\S.*", message = "must not be blank")
    private String firstName;

    @Pattern(regexp = ".*\\S.*", message = "must not be blank")
    private String lastName;

    @Past
    private LocalDate dateOfBirth;

    @Size(min = 6, max = 10, message = "must be between 6 and 10 characters")
    @Pattern(regexp = "^[a-zA-Z0-9]+$", message = "must contain only letters and digits")
    private String passportNumber;
}
