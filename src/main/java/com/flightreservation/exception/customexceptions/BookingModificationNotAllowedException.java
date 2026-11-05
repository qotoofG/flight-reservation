package com.flightreservation.exception.customexceptions;

public class BookingModificationNotAllowedException extends ConflictException{
    public BookingModificationNotAllowedException(String attemptedChange) {
        super("Booking modification not allowed: " + attemptedChange);
    }
}
