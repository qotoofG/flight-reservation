package com.flightreservation.controller;

import com.flightreservation.dto.request.CreateFlightRequestDTO;
import com.flightreservation.dto.request.UpdateFlightRequestDTO;
import com.flightreservation.dto.response.*;
import com.flightreservation.enums.BookingStatus;
import com.flightreservation.service.AdminFlightService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RequiredArgsConstructor
@RestController
@Tag(
        name = "Admin - Flight Management",
        description = "Administrative operations for managing flights and viewing bookings."
)
@SecurityRequirement(name = "basicAuth")
@RequestMapping("/admin")
public class AdminFlightController {
    private final AdminFlightService service;

    @Operation(summary = "Create a flight",
            description = "Creates a new flight using the supplied flight details.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Flight created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid flight details",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "401", description = "Authentication required",content = @Content),
            @ApiResponse(responseCode = "403", description = "Administrator access required",content = @Content),
            @ApiResponse(responseCode = "409", description = "Flight conflicts with an existing flight",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "500", description = "Unexpected server error",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    @PostMapping("/flights")
    public ResponseEntity<FlightResponseDTO>createFlight (@Valid @RequestBody CreateFlightRequestDTO request){
        FlightResponseDTO response = service.createFlight(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(
            summary = "Update a flight",
            description = "Updates the specified flight using the supplied fields."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Flight updated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid update details",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "401", description = "Authentication required",content = @Content),
            @ApiResponse(responseCode = "403", description = "Administrator access required",content = @Content),
            @ApiResponse(responseCode = "404", description = "Flight not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "409", description = "Flight update conflicts with existing data",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "500", description = "Unexpected server error",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    @PatchMapping("/flights/{flightId}")
    public ResponseEntity<FlightResponseDTO>updateFlight (@PathVariable Long flightId,@Valid @RequestBody UpdateFlightRequestDTO request){
        FlightResponseDTO response = service.updateFlight(flightId,request);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @Operation(
            summary = "Delete a flight",
            description = "Deletes the specified flight."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Flight deleted successfully"),
            @ApiResponse(responseCode = "401", description = "Authentication required",content = @Content),
            @ApiResponse(responseCode = "403", description = "Administrator access required",content = @Content),
            @ApiResponse(responseCode = "404", description = "Flight not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "409", description = "Flight cannot be deleted",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "500", description = "Unexpected server error",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    @DeleteMapping("/flights/{flightId}")
    public ResponseEntity<DeleteFlightResponseDTO>deleteFlight(@PathVariable Long flightId){
        DeleteFlightResponseDTO response = service.deleteFlight(flightId);
        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "Cancel a flight",
            description = "Cancels the specified flight and handles its active bookings according to the cancellation rules."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Flight cancelled successfully"),
            @ApiResponse(responseCode = "401", description = "Authentication required",content = @Content),
            @ApiResponse(responseCode = "403", description = "Administrator access required",content = @Content),
            @ApiResponse(responseCode = "404", description = "Flight not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "409", description = "Flight cannot be cancelled",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "500", description = "Unexpected server error",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    @PostMapping("/flights/{flightId}/cancel")
    public ResponseEntity<CancelFlightResponseDTO>cancelFlight(@PathVariable Long flightId){
        CancelFlightResponseDTO response = service.cancelFlight(flightId);
        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "View bookings",
            description = "Retrieves a paginated list of bookings. Results can optionally be filtered by flight ID, departure date, and booking status."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Bookings retrieved successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid filter or pagination parameters",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "401", description = "Authentication required",content = @Content),
            @ApiResponse(responseCode = "403", description = "Administrator access required",content = @Content),
            @ApiResponse(responseCode = "500", description = "Unexpected server error",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    @GetMapping("/bookings")
    public ResponseEntity<PageResponseDTO<BookingResponseDTO>> viewBookings(
            @RequestParam(required = false) Long flightId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false) BookingStatus bookingStatus,
            @PageableDefault(size = 20) Pageable pageable
    ){
        PageResponseDTO<BookingResponseDTO> bookings = service.viewBookings(flightId,date,bookingStatus,pageable);
        return ResponseEntity.ok(bookings);
    }


}
