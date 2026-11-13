package com.flightreservation.repository;

import com.flightreservation.entity.Booking;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.ZonedDateTime;
import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking,Long> {

    Optional<Booking> findByBookingReference (
            String bookingReference);

    boolean existsByBookingReference(String bookingReference);

    boolean existsByFlight_Id(Long flightId);

    Page<Booking> findByFlight_Id(
            Long flightId,
            Pageable pageable
    );

    @Query("""
            SELECT b
            FROM Booking b
            JOIN b.flight f
            WHERE f.departureDateTime >= :start 
            AND f.departureDateTime < :end
            """)
    Page<Booking>findBookingsByDepartureDateTimeRange(
            @Param("start") ZonedDateTime start,
            @Param("end") ZonedDateTime end,
            Pageable pageable
    );

    @Query("""
            SELECT b
            FROM Booking b
            JOIN b.flight f
            WHERE f.id = :flightId
            AND f.departureDateTime >= :start
            AND f.departureDateTime < :end
            """)
    Page<Booking>findBookingsByFlightIdAndDepartureDateTimeRange(
            @Param("flightId") Long flightId,
            @Param("start") ZonedDateTime start,
            @Param("end") ZonedDateTime end,
            Pageable pageable
    );



}
