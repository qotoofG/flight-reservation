package com.flightreservation.exception.customexceptions;

public class MaxVerificationAttemptsExceededException extends RuntimeException{
    public MaxVerificationAttemptsExceededException(){
        super("Maximum verification attempts exceeded. Your booking has been cancelled.");
    }
}
