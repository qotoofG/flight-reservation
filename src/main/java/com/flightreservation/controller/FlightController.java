package com.flightreservation.controller;

import com.flightreservation.dto.response.ErrorResponseDTO;
import com.flightreservation.dto.response.FlightDetailsResponseDTO;
import com.flightreservation.dto.response.FlightSummaryResponseDTO;
import com.flightreservation.dto.response.PageResponseDTO;
import com.flightreservation.service.FlightService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@Tag(
        name = "Public - Flights",
        description = "Public endpoints for searching available flights and retrieving flight details."
)
@RequestMapping("/flights")
public class FlightController {
    private final FlightService service;

    @Operation(
            summary = "Search flights",
            description = "Searches for flights using departure airport, destination airport, and travel date. Results are paginated."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Flights retrieved successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid filter or pagination parameters",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "500", description = "Unexpected server error",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    @GetMapping
    public ResponseEntity<PageResponseDTO<FlightSummaryResponseDTO>> searchFlights(
           @RequestParam @Pattern(regexp = "^[A-Za-z]{3}$", message = "must be a 3-letter airport code") String from,
           @RequestParam @Pattern(regexp = "^[A-Za-z]{3}$", message = "must be a 3-letter airport code") String to,
           @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) @FutureOrPresent LocalDate date,
           @PageableDefault(size = 20, sort = {"departureDateTime"}) Pageable  pageable
    ){
        PageResponseDTO<FlightSummaryResponseDTO> flights = service.searchFlights(from,to,date,pageable);
        return ResponseEntity.ok(flights);
    }

    @Operation(
            summary = "Get flight details",
            description = "Retrieves detailed information about a flight using its ID."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Flight details retrieved successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid flight ID",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "404", description = "Flight not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "500", description = "Unexpected server error",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    @GetMapping("/{flightId}")
    public ResponseEntity<FlightDetailsResponseDTO>getFlightDetails(@PathVariable Long flightId){
        FlightDetailsResponseDTO flight = service.getFlightDetails(flightId);
        return ResponseEntity.ok(flight);
    }

}
