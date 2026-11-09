package com.flightreservation.controller;

import com.flightreservation.dto.response.FlightDetailsResponseDTO;
import com.flightreservation.dto.response.FlightSummaryResponseDTO;
import com.flightreservation.dto.response.PageResponseDTO;
import com.flightreservation.service.FlightService;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Pattern;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RequiredArgsConstructor
@RestController
@RequestMapping("/flights")
public class FlightController {
    private final FlightService service;

    @GetMapping
    public ResponseEntity<PageResponseDTO<FlightSummaryResponseDTO>> searchFlights(
           @RequestParam @Pattern(regexp = "^[A-Za-z]{3}$", message = "must be a 3-letter airport code") String from,
           @RequestParam @Pattern(regexp = "^[A-Za-z]{3}$", message = "must be a 3-letter airport code") String to,
           @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) @FutureOrPresent LocalDate date,
           @PageableDefault(size = 20, sort = {"basePrice","departureDateTime"}) Pageable  pageable
    ){
        PageResponseDTO<FlightSummaryResponseDTO> flights = service.searchFlights(from,to,date,pageable);
        return ResponseEntity.ok(flights);
    }

    @GetMapping("/{flightId}")
    public ResponseEntity<FlightDetailsResponseDTO>getFlightDetails(@PathVariable Long flightId){
        FlightDetailsResponseDTO flight = service.getFlightDetails(flightId);
        return ResponseEntity.ok(flight);
    }

}
