package com.flightreservation.exception.customexceptions;

public class FlightDeletionNotAllowedException extends ConflictException{
    public FlightDeletionNotAllowedException(Long flightId) {
        super("Flight " + flightId + " can't be deleted because it has bookings");
    }
}
