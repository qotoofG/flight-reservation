package com.flightreservation.controller;

import com.flightreservation.dto.request.CreateFlightRequestDTO;
import com.flightreservation.dto.request.UpdateFlightRequestDTO;
import com.flightreservation.dto.response.*;
import com.flightreservation.enums.BookingStatus;
import com.flightreservation.service.AdminFlightService;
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
@RequestMapping("/admin")
public class AdminFlightController {
    private final AdminFlightService service;

    @PostMapping("/flights")
    public ResponseEntity<FlightResponseDTO>createFlight (@Valid @RequestBody CreateFlightRequestDTO request){
        FlightResponseDTO response = service.createFlight(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PatchMapping("/flights/{flightId}")
    public ResponseEntity<FlightResponseDTO>updateFlight (@PathVariable Long flightId,@Valid @RequestBody UpdateFlightRequestDTO request){
        FlightResponseDTO response = service.updateFlight(flightId,request);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @DeleteMapping("/flights/{flightId}")
    public ResponseEntity<DeleteFlightResponseDTO>deleteFlight(@PathVariable Long flightId){
        DeleteFlightResponseDTO response = service.deleteFlight(flightId);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/flights/{flightId}/cancel")
    public ResponseEntity<CancelFlightResponseDTO>cancelFlight(@PathVariable Long flightId){
        CancelFlightResponseDTO response = service.cancelFlight(flightId);
        return ResponseEntity.ok(response);
    }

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
