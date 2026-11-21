package com.flightreservation.scheduler;

import com.flightreservation.service.FlightCompletionService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class FlightCompletionScheduler {

    private final FlightCompletionService service;

    @Scheduled(fixedRate = 300000) // Every 5 minutes
    public void completeArrivedFlights(){
        service.completeArrivedFlights();
    }

}
