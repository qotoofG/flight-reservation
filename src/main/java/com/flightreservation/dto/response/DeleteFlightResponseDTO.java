package com.flightreservation.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class DeleteFlightResponseDTO {
    private Long flightId;
    private String message;
}
