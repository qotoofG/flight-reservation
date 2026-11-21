package com.flightreservation.repository;

import com.flightreservation.entity.Booking;
import com.flightreservation.enums.BookingStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking,Long> {

    Optional<Booking> findByBookingReference (
            String bookingReference);

    boolean existsByBookingReference(String bookingReference);

    boolean existsByFlight_IdAndBookingStatusNot(Long flightId , BookingStatus bookingStatus);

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

    Page<Booking> findByBookingStatus(
            BookingStatus bookingStatus,
            Pageable pageable
    );

    Page<Booking> findByFlight_IdAndBookingStatus(
            Long flightId,
            BookingStatus bookingStatus,
            Pageable pageable
    );

    @Query(
            value = """
        SELECT b.*
        FROM booking b
        JOIN flight f ON b.flight_id = f.id
        WHERE CAST(
            f.departure_date_time AT TIME ZONE (
                CASE f.departure_airport_code
                    WHEN 'DFW' THEN 'America/Chicago'
                    WHEN 'ORD' THEN 'America/Chicago'
                    WHEN 'JFK' THEN 'America/New_York'
                    WHEN 'ATL' THEN 'America/New_York'
                    WHEN 'MIA' THEN 'America/New_York'
                    WHEN 'DEN' THEN 'America/Denver'
                    WHEN 'LAX' THEN 'America/Los_Angeles'
                    WHEN 'SFO' THEN 'America/Los_Angeles'
                    WHEN 'SEA' THEN 'America/Los_Angeles'
                    WHEN 'LHR' THEN 'Europe/London'
                    ELSE 'UTC'
                END
            ) AS DATE
        ) = :date
        AND (CAST(:bookingStatus AS VARCHAR) IS NULL
            OR b.booking_status = CAST(:bookingStatus AS VARCHAR))
        """,
            countQuery = """
        SELECT COUNT(*)
        FROM booking b
        JOIN flight f ON b.flight_id = f.id
        WHERE CAST(
            f.departure_date_time AT TIME ZONE (
                CASE f.departure_airport_code
                    WHEN 'DFW' THEN 'America/Chicago'
                    WHEN 'ORD' THEN 'America/Chicago'
                    WHEN 'JFK' THEN 'America/New_York'
                    WHEN 'ATL' THEN 'America/New_York'
                    WHEN 'MIA' THEN 'America/New_York'
                    WHEN 'DEN' THEN 'America/Denver'
                    WHEN 'LAX' THEN 'America/Los_Angeles'
                    WHEN 'SFO' THEN 'America/Los_Angeles'
                    WHEN 'SEA' THEN 'America/Los_Angeles'
                    WHEN 'LHR' THEN 'Europe/London'
                    ELSE 'UTC'
                END
            ) AS DATE
        ) = :date
        AND (CAST(:bookingStatus AS VARCHAR) IS NULL
            OR b.booking_status = CAST(:bookingStatus AS VARCHAR))
        """,
            nativeQuery = true
    )
    Page<Booking> findBookingsByDepartureLocalDate(
            @Param("date") LocalDate date,
            @Param("bookingStatus") String bookingStatus,
            Pageable pageable
    );

}
