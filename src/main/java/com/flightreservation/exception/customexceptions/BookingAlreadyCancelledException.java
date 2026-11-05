package com.flightreservation.exception.customexceptions;

public class BookingAlreadyCancelledException extends ConflictException{
    public BookingAlreadyCancelledException(String bookingReference) {
        super("Booking " + bookingReference + " is already cancelled");
    }
}
