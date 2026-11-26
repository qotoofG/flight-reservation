package com.flightreservation.exception.customexceptions;

public class FlightDeletionNotAllowedException extends ConflictException{
    public FlightDeletionNotAllowedException() {
        super("Flight can't be deleted because it has bookings");
    }
}
