package com.flightreservation.repository;

import com.flightreservation.entity.Booking;
import com.flightreservation.entity.BookingVerification;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookingVerificationRepository extends JpaRepository<BookingVerification, Long> {

  Optional<BookingVerification> findByBooking(Booking booking);
}
