package com.flightreservation.exception.customexceptions;

public class BookingAlreadyConfirmedException extends ConflictException{
    public BookingAlreadyConfirmedException(String bookingReference) {
        super("Booking " + bookingReference + " is already confirmed");
    }
}
