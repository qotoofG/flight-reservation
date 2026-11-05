package com.flightreservation.exception.customexceptions;

public class FlightNotFoundException extends ResourceNotFoundException{

    public FlightNotFoundException(Long flightId) {
        super("Flight not found with id: " + flightId);
    }
}
