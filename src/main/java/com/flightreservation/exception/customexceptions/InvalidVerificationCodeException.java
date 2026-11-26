package com.flightreservation.exception.customexceptions;

public class InvalidVerificationCodeException extends RuntimeException{
    public InvalidVerificationCodeException (){
        super("The verification code is incorrect. Please try again.");
    }
}
