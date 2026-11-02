package com.flightreservation.repository;

import com.flightreservation.entity.Booking;
import com.flightreservation.entity.BookingVerification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BookingVerificationRepository extends JpaRepository<BookingVerification,Long> {

    Optional<BookingVerification>findByBooking(
            Booking booking);

}
