package com.flightreservation.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class UpdateBookingRequestDTO {

    @Size(min = 1, message = "must contain at least one passenger update")
    private List<@Valid PassengerUpdateDTO> passengers;

    @Email
    @Pattern(regexp = ".*\\S.*", message = "must not be blank")
    private String contactEmail;

    @Pattern(regexp = "^\\+?[0-9 ()-]{7,20}$", message = "invalid phone number")
    private String contactPhoneNumber;
}
