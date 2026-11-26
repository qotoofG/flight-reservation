package com.flightreservation.exception.customexceptions;

public class FlightNoLongerAvailableException extends ConflictException{
    public FlightNoLongerAvailableException() {
        super("This flight has already departed or is no longer available.");
    }
}
