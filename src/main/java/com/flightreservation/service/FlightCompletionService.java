package com.flightreservation.service;

import com.flightreservation.entity.Booking;
import com.flightreservation.entity.Flight;
import com.flightreservation.enums.BookingStatus;
import com.flightreservation.enums.FlightStatus;
import com.flightreservation.repository.BookingRepository;
import com.flightreservation.repository.FlightRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class FlightCompletionService {
    private final FlightRepository repo;
    private final BookingRepository bookingRepository;
    @Transactional
    public void completeArrivedFlights(){

        ZonedDateTime currentTime = ZonedDateTime.now(ZoneOffset.UTC);

        List<Flight> flights = repo.findByArrivalDateTimeBeforeAndFlightStatusNotIn(
                currentTime,
                List.of(FlightStatus.CANCELLED,FlightStatus.COMPLETED)
        );

        if (flights.isEmpty()) {
            return;
        }

        for( Flight flight : flights){
            flight.setFlightStatus(FlightStatus.COMPLETED);
        }

        List<Long> flightIds = flights.stream()
                .map(Flight::getId)
                .toList();

        List<Booking> bookings = bookingRepository.findByFlight_IdInAndBookingStatus(
                flightIds,
                BookingStatus.CONFIRMED
        );

        for (Booking booking : bookings) {
            booking.complete();
        }
    }
}
