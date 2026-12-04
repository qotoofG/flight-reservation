package com.flightreservation.mapper;

import com.flightreservation.dto.response.BookingResponseDTO;
import com.flightreservation.dto.response.PassengerResponseDTO;
import com.flightreservation.dto.response.StartBookingResponseDTO;
import com.flightreservation.entity.Booking;
import com.flightreservation.entity.BookingVerification;
import com.flightreservation.entity.Passenger;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
public class BookingMapper {

    private final FlightMapper flightMapper;

    private String maskPassportNumber(String passportNumber){
        if(passportNumber == null || passportNumber.length() <= 3){
            return "***";
        }
        return "*".repeat(passportNumber.length() - 3)
                + passportNumber.substring(passportNumber.length() - 3);
    }

    private PassengerResponseDTO toPassengerResponse(Passenger passenger, boolean maskPassport) {
        return new PassengerResponseDTO(
                passenger.getId(),
                passenger.getFirstName(),
                passenger.getLastName(),
                passenger.getDateOfBirth(),
                maskPassport
                ? maskPassportNumber(passenger.getPassportNumber())
                : passenger.getPassportNumber()
        );
    }

    private BookingResponseDTO buildBookingResponse(Booking booking,boolean maskPassports){
        return BookingResponseDTO.builder()
                .bookingReference(booking.getBookingReference())
                .bookingStatus(booking.getBookingStatus())
                .contactEmail(booking.getContactEmail())
                .contactPhone(booking.getContactPhoneNumber())
                .flightClass(booking.getFlightClass())
                .totalPrice(booking.getTotalPrice())
                .passengers(
                        booking.getPassengers().stream()
                                .map(passenger -> toPassengerResponse(passenger,maskPassports))
                                .toList()
                )
                .flight(flightMapper.toFlightBooking(booking.getFlight()))
                .build();
    }

    // Full details: for admin use.
    public BookingResponseDTO toBookingResponse(Booking booking){
        return buildBookingResponse(booking, false);
    }

    // Customer-facing: passport numbers are masked.
    public BookingResponseDTO toCustomerBookingResponse(Booking booking) {
        return buildBookingResponse(booking, true);
    }

    public StartBookingResponseDTO toStartBookingResponse(
            Booking booking, BookingVerification verification) {

        return new StartBookingResponseDTO(
                booking.getBookingReference(),
                booking.getBookingStatus(),
                booking.getTotalPrice(),
                verification.getExpiresAt(),
                "Booking created successfully. Check your email for the verification code."
        );
    }


}
