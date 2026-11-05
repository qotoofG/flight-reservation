package com.flightreservation.exception.customexceptions;

public class InvalidVerificationCodeException extends RuntimeException{
    public InvalidVerificationCodeException (){
        super("Invalid verification code");
    }
}
