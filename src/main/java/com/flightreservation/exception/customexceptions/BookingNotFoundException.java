package com.flightreservation.exception.customexceptions;

public class BookingNotFoundException extends ResourceNotFoundException{
    public BookingNotFoundException(String bookingReference) {
        super("Booking not found with BookingReference: " + bookingReference);
    }
}
