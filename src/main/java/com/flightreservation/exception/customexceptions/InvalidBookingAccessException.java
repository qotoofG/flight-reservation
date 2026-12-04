package com.flightreservation.exception.customexceptions;

public class InvalidBookingAccessException extends RuntimeException{
    public InvalidBookingAccessException() {
        super("Unable to verify booking details.");
    }
}
