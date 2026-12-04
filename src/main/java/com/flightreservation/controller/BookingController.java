package com.flightreservation.controller;

import com.flightreservation.dto.request.StartBookingRequestDTO;
import com.flightreservation.dto.request.UpdateBookingRequestDTO;
import com.flightreservation.dto.request.VerifyBookingRequestDTO;
import com.flightreservation.dto.response.BookingResponseDTO;
import com.flightreservation.dto.response.CancelBookingResponseDTO;
import com.flightreservation.dto.response.StartBookingResponseDTO;
import com.flightreservation.service.BookingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RequiredArgsConstructor
@RestController
@RequestMapping("/bookings")
public class BookingController {
    private final BookingService service;

    @PostMapping
    public ResponseEntity<StartBookingResponseDTO> startBooking(@Valid @RequestBody StartBookingRequestDTO request){
        StartBookingResponseDTO response = service.startBooking(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/{bookingReference}/verify")
    public ResponseEntity<BookingResponseDTO> verifyBooking(@PathVariable String bookingReference, @Valid @RequestBody VerifyBookingRequestDTO request){
        BookingResponseDTO response = service.verifyBooking(bookingReference,request);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @GetMapping("/{bookingReference}")
    public ResponseEntity<BookingResponseDTO> getBooking(@PathVariable String bookingReference, @RequestParam String lastName){
        BookingResponseDTO response = service.getBooking(bookingReference,lastName);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{bookingReference}")
    public ResponseEntity<BookingResponseDTO> updateBooking(@PathVariable String bookingReference, @RequestParam String lastName, @Valid @RequestBody UpdateBookingRequestDTO request){
        BookingResponseDTO response = service.updateBooking(bookingReference,lastName,request);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @DeleteMapping("/{bookingReference}")
    public ResponseEntity<CancelBookingResponseDTO> cancelBooking(@PathVariable String bookingReference, @RequestParam String lastName){
        CancelBookingResponseDTO response = service.cancelBooking(bookingReference,lastName);
        return ResponseEntity.ok(response);
    }
}
