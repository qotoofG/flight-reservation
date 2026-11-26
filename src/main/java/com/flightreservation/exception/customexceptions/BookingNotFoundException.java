package com.flightreservation.exception.customexceptions;

public class BookingNotFoundException extends ResourceNotFoundException{
    public BookingNotFoundException() {
        super("Booking not found ");
    }
}
