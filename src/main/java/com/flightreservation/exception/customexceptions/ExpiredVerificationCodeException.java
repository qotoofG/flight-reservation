package com.flightreservation.exception.customexceptions;

public class ExpiredVerificationCodeException extends RuntimeException{
    public ExpiredVerificationCodeException(){
        super("Expired verification code. Your booking has been cancelled.");
    }
}
