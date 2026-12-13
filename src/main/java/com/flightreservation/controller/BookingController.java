package com.flightreservation.controller;

import com.flightreservation.dto.request.StartBookingRequestDTO;
import com.flightreservation.dto.request.UpdateBookingRequestDTO;
import com.flightreservation.dto.request.VerifyBookingRequestDTO;
import com.flightreservation.dto.response.BookingResponseDTO;
import com.flightreservation.dto.response.CancelBookingResponseDTO;
import com.flightreservation.dto.response.ErrorResponseDTO;
import com.flightreservation.dto.response.StartBookingResponseDTO;
import com.flightreservation.service.BookingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RequiredArgsConstructor
@RestController
@Tag(
        name = "Customer - Bookings",
        description = "Public endpoints for creating, verifying, retrieving, updating, and cancelling flight bookings."
)
@RequestMapping("/bookings")
public class BookingController {
    private final BookingService service;

    @Operation(
            summary = "Start a booking",
            description = "Creates a pending booking, reserves the required seats, and initiates email verification."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Booking created and verification initiated"),
            @ApiResponse(responseCode = "400", description = "Invalid booking details",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "404", description = "Flight not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "409", description = "Booking conflicts with existing data or insufficient seats",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "500", description = "Unexpected server error",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    @PostMapping
    public ResponseEntity<StartBookingResponseDTO> startBooking(@Valid @RequestBody StartBookingRequestDTO request){
        StartBookingResponseDTO response = service.startBooking(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(
            summary = "Verify a booking",
            description = "Verifies a pending booking using the verification code sent to the customer's email."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Booking verified successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid verification code",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "404", description = "Booking not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "409", description = "Maximum verification attempts exceeded",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "410", description = "Verification code expired",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "500", description = "Unexpected server error",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    @PostMapping("/{bookingReference}/verify")
    public ResponseEntity<BookingResponseDTO> verifyBooking(@PathVariable String bookingReference, @Valid @RequestBody VerifyBookingRequestDTO request){
        BookingResponseDTO response = service.verifyBooking(bookingReference,request);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @Operation(
            summary = "Retrieve a booking",
            description = "Retrieves booking details using the booking reference and passenger last name."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Booking retrieved successfully"),
            @ApiResponse(responseCode = "400", description = "Missing or invalid request parameters",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "404", description = "Booking not found or access could not be verified",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "500", description = "Unexpected server error",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    @GetMapping("/{bookingReference}")
    public ResponseEntity<BookingResponseDTO> getBooking(@PathVariable String bookingReference, @RequestParam String lastName){
        BookingResponseDTO response = service.getBooking(bookingReference,lastName);
        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "Update a booking",
            description = "Updates an existing booking using its reference, passenger last name, and supplied changes."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Booking updated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request or update details",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "404", description = "Booking not found or access could not be verified",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "409", description = "Booking cannot be updated due to a conflict",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "500", description = "Unexpected server error",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    @PatchMapping("/{bookingReference}")
    public ResponseEntity<BookingResponseDTO> updateBooking(@PathVariable String bookingReference, @RequestParam String lastName, @Valid @RequestBody UpdateBookingRequestDTO request){
        BookingResponseDTO response = service.updateBooking(bookingReference,lastName,request);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @Operation(
            summary = "Cancel a booking",
            description = "Cancels an existing booking using its reference and passenger last name. The response indicates refund eligibility according to the cancellation rules."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Booking cancellation processed successfully"),
            @ApiResponse(responseCode = "400", description = "Missing or invalid request parameters",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "404", description = "Booking not found or access could not be verified",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "409", description = "Booking cannot be cancelled due to its current status",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class))),
            @ApiResponse(responseCode = "500", description = "Unexpected server error",
                    content = @Content(schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    @DeleteMapping("/{bookingReference}")
    public ResponseEntity<CancelBookingResponseDTO> cancelBooking(@PathVariable String bookingReference, @RequestParam String lastName){
        CancelBookingResponseDTO response = service.cancelBooking(bookingReference,lastName);
        return ResponseEntity.ok(response);
    }
}
