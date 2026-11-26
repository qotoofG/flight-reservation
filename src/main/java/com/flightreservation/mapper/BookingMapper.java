package com.flightreservation.mapper;

import com.flightreservation.dto.response.BookingResponseDTO;
import com.flightreservation.dto.response.PassengerResponseDTO;
import com.flightreservation.dto.response.StartBookingResponseDTO;
import com.flightreservation.entity.Booking;
import com.flightreservation.entity.BookingVerification;
import com.flightreservation.entity.Passenger;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class BookingMapper {

    private final FlightMapper flightMapper;

    private PassengerResponseDTO toPassengerResponse(Passenger passenger) {
        return new PassengerResponseDTO(
                passenger.getFirstName(),
                passenger.getLastName(),
                passenger.getDateOfBirth(),
                passenger.getPassportNumber()
        );
    }
    public BookingResponseDTO toBookingResponse(Booking booking){
        return BookingResponseDTO.builder()
                .bookingReference(booking.getBookingReference())
                .bookingStatus(booking.getBookingStatus())
                .contactEmail(booking.getContactEmail())
                .contactPhone(booking.getContactPhoneNumber())
                .flightClass(booking.getFlightClass())
                .totalPrice(booking.getTotalPrice())
                .passengers(
                        booking.getPassengers().stream()
                                .map(this::toPassengerResponse)
                                .toList()
                )
                .flight(flightMapper.toFlightBooking(booking.getFlight()))
                .build();
    }

    public StartBookingResponseDTO toStartBookingResponse(
            Booking booking, BookingVerification verification) {

        return new StartBookingResponseDTO(
                booking.getBookingReference(),
                booking.getBookingStatus(),
                verification.getExpiresAt(),
                "Booking created successfully. Please verify your booking."
        );
    }


}
