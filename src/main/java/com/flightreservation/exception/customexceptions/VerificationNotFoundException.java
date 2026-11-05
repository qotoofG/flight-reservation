package com.flightreservation.exception.customexceptions;

public class VerificationNotFoundException extends ResourceNotFoundException{
    public VerificationNotFoundException(String bookingReference) {
        super("Verification not found with BookingReference" + bookingReference);
    }
}
