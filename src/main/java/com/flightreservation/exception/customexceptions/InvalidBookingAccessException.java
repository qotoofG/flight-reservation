package com.flightreservation.exception.customexceptions;

public class InvalidBookingAccessException extends RuntimeException{
    public InvalidBookingAccessException() {
        super("Invalid lastName");
    }
}
