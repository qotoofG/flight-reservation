package com.flightreservation.service;

import com.flightreservation.dto.request.CreateFlightRequestDTO;
import com.flightreservation.dto.request.UpdateFlightRequestDTO;
import com.flightreservation.dto.response.*;
import com.flightreservation.entity.Booking;
import com.flightreservation.entity.Flight;
import com.flightreservation.enums.BookingStatus;
import com.flightreservation.enums.FlightStatus;
import com.flightreservation.exception.customexceptions.ConflictException;
import com.flightreservation.exception.customexceptions.FlightDeletionNotAllowedException;
import com.flightreservation.exception.customexceptions.FlightNotFoundException;
import com.flightreservation.mapper.BookingMapper;
import com.flightreservation.mapper.FlightMapper;
import com.flightreservation.repository.BookingRepository;
import com.flightreservation.repository.FlightRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminFlightService {
    private final FlightRepository repo;
    private final BookingRepository bookingRepo;
    private final FlightMapper mapper;
    private final BookingMapper bookingMapper;

    private void validateFlightSchedule(ZonedDateTime departure , ZonedDateTime arrival){
        if(!departure.toInstant().isAfter(Instant.now())){
            throw new IllegalArgumentException("Departure date/time must be in the future");
        }
        if(!departure.isBefore(arrival)){
            throw new IllegalArgumentException("Arrival date/time must be after departure date/time");
        }
        Duration duration = Duration.between(
                departure.toInstant(),
                arrival.toInstant()
        );
        if (duration.compareTo(Duration.ofHours(24)) > 0) {
            throw new IllegalArgumentException("Flight duration cannot exceed 24 hours");
        }
    }

    @Transactional
    public FlightResponseDTO createFlight (CreateFlightRequestDTO request){
        String flightNumber = request.getFlightNumber().strip().toUpperCase();
        String from = request.getDepartureAirportCode().strip().toUpperCase();
        String to = request.getArrivalAirportCode().strip().toUpperCase();
        String airline = request.getAirline().strip();

        if(from.equals(to)){
            throw new IllegalArgumentException("Departure and arrival airports must be different");
        }

        validateFlightSchedule(request.getDepartureDateTime(),request.getArrivalDateTime());

        if(repo.existsByFlightNumberAndDepartureDateTime(flightNumber, request.getDepartureDateTime())){
            throw new ConflictException("A flight with this flight number and departure date/time already exists");
        }

        Flight flight = mapper.toEntity(request, flightNumber, airline, from, to);

        Flight savedFlight = repo.save(flight);

        return mapper.toFlightResponse(savedFlight, "Flight created successfully");

    }

    @Transactional
    public FlightResponseDTO updateFlight(Long flightId, UpdateFlightRequestDTO request){
        Flight flight = repo.findByIdForUpdate(flightId).orElseThrow(
                () -> new FlightNotFoundException(flightId)
        );

        if (flight.getFlightStatus() == FlightStatus.CANCELLED
                || flight.getFlightStatus() == FlightStatus.COMPLETED) {
            throw new ConflictException(
                    "Cancelled or completed flights cannot be updated"
            );
        }

        if (!flight.getDepartureDateTime().toInstant().isAfter(Instant.now())) {
            throw new ConflictException("Flight has already departed and cannot be updated");
        }

        if (request.getDepartureDateTime() == null
                && request.getArrivalDateTime() == null
                && request.getBasePrice() == null) {
            throw new IllegalArgumentException(
                    "At least one field must be provided to update the flight"
            );
        }

        if (request.getDepartureDateTime() != null
                && request.getArrivalDateTime() == null) {
            throw new IllegalArgumentException(
                    "Arrival date/time must be provided when changing departure date/time"
            );
        }

        if (request.getDepartureDateTime() == null
                && request.getArrivalDateTime() != null) {
            throw new IllegalArgumentException(
                    "Arrival date/time cannot be updated independently"
            );
        }

        if (request.getDepartureDateTime() != null) {
            ZonedDateTime newDeparture = request.getDepartureDateTime();
            ZonedDateTime newArrival = request.getArrivalDateTime();

            if (!newDeparture.isAfter(flight.getDepartureDateTime())) {
                throw new IllegalArgumentException(
                        "New departure date/time must be later than the current departure date/time");
            }

            validateFlightSchedule(newDeparture, newArrival);

            if (repo.existsByFlightNumberAndDepartureDateTimeAndIdNot(
                    flight.getFlightNumber(), newDeparture, flightId)) {
                throw new ConflictException(
                        "Another flight already exists with this flight number and departure date/time");
            }
            flight.setDepartureDateTime(newDeparture);
            flight.setArrivalDateTime(newArrival);
            flight.setFlightStatus(FlightStatus.DELAYED);
        }
        if (request.getBasePrice() != null) {
            if (flight.getAvailableSeats() == 0) {
                throw new ConflictException(
                        "Cannot update the price of a fully booked flight"
                );
            }

            flight.setBasePrice(request.getBasePrice());
        }

        return mapper.toFlightResponse(flight, "Flight updated successfully");
    }

    @Transactional
    public DeleteFlightResponseDTO deleteFlight(Long flightId){
        Flight flight = repo.findByIdForUpdate(flightId).orElseThrow(
                () -> new FlightNotFoundException(flightId)
        );
        if (bookingRepo.existsByFlight_IdAndBookingStatusNot(
                flightId, BookingStatus.CANCELLED)) {
            throw new FlightDeletionNotAllowedException();
        }
        repo.delete(flight);
        return new DeleteFlightResponseDTO(flightId, "Flight has been deleted");
    }

    @Transactional
    public CancelFlightResponseDTO cancelFlight(Long flightId){
        Flight flight = repo.findByIdForUpdate(flightId)
                .orElseThrow(() -> new FlightNotFoundException(flightId));

        if (flight.getFlightStatus() == FlightStatus.CANCELLED) {
            throw new ConflictException("Flight is already cancelled");
        }

        if (flight.getFlightStatus() == FlightStatus.COMPLETED) {
            throw new ConflictException("Completed flights cannot be cancelled");
        }

        if (!flight.getDepartureDateTime().toInstant().isAfter(Instant.now())) {
            throw new ConflictException("Departed flights cannot be cancelled");
        }

        List<Booking> activeBookings = bookingRepo.findActiveBookingsForFlight(
                flightId,
                List.of(
                        BookingStatus.PENDING_VERIFICATION,
                        BookingStatus.CONFIRMED
                )
        );

        for (Booking booking : activeBookings) {
            booking.cancel();
        }

        flight.setFlightStatus(FlightStatus.CANCELLED);

        return CancelFlightResponseDTO.builder()
                .flightId(flight.getId())
                .flightStatus(flight.getFlightStatus())
                .cancelledBookings(activeBookings.size())
                .message("Flight cancelled successfully. All active bookings have been cancelled. Refund processing is not available in V1.")
                .build();

    }

    @Transactional(readOnly = true)
    public PageResponseDTO<BookingResponseDTO> viewBookings(Long flightId, LocalDate date, BookingStatus bookingStatus, Pageable pageable){
        Page<Booking> bookings;

        if (flightId != null){
           if(!repo.existsById(flightId)) {
               throw new FlightNotFoundException(flightId);
           }
            if (bookingStatus != null){
                bookings = bookingRepo.findByFlight_IdAndBookingStatus(
                        flightId, bookingStatus, pageable
                );
            }else {
                bookings = bookingRepo.findByFlight_Id(flightId, pageable);
            }
        }
        else if (date != null){
            bookings = bookingRepo.findBookingsByDepartureLocalDate(
                    date,
                    bookingStatus == null ? null : bookingStatus.name(),
                    pageable
            );
        }
        else if (bookingStatus != null){
            bookings = bookingRepo.findByBookingStatus(
                    bookingStatus, pageable
            );
        }
        else {
            throw new IllegalArgumentException(
                    "At least one search filter must be provided."
            );
        }
        Page<BookingResponseDTO> bookingDto = bookings.map(
                bookingMapper::toBookingResponse
        );

        return PageResponseDTO.<BookingResponseDTO>builder()
                .content(bookingDto.getContent())
                .page(bookingDto.getNumber())
                .size(bookingDto.getSize())
                .totalElements(bookingDto.getTotalElements())
                .totalPages(bookingDto.getTotalPages())
                .build();
    }
}
