package com.flightreservation.exception.customexceptions;

public class InsufficientSeatsException extends ConflictException{
    public InsufficientSeatsException(int requested , int available) {
        super("Requested " + requested + " seats but only " + available + "available");
    }
}
