package com.flightreservation.dto.request;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
public class PassengerUpdateDTO {

    @Pattern(regexp = ".*\\S.*", message = "must not be blank")
    private String firstName;

    @Pattern(regexp = ".*\\S.*", message = "must not be blank")
    private String lastName;

    @Past
    private LocalDate dateOfBirth;

    @NotBlank
    @Size(max = 20)
    private String passportNumber;
}
