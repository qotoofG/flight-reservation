package com.flightreservation.service;

import com.flightreservation.entity.Flight;
import com.flightreservation.enums.FlightStatus;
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
    @Transactional
    public void completeArrivedFlights(){
        ZonedDateTime currentTime = ZonedDateTime.now(ZoneOffset.UTC);
        List<Flight> flights = repo.findByArrivalDateTimeBeforeAndFlightStatusNotIn(
                currentTime,
                List.of(FlightStatus.CANCELLED,FlightStatus.COMPLETED)
        );
        for( Flight flight : flights){
            flight.setFlightStatus(FlightStatus.COMPLETED);
        }
    }
}
