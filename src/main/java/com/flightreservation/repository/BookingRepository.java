package com.flightreservation.repository;

import com.flightreservation.entity.Booking;
import com.flightreservation.enums.BookingStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.Collection;
import java.util.List;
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

    List<Booking> findByFlight_IdInAndBookingStatus(
            Collection<Long> flightIds,
            BookingStatus bookingStatus
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT b
        FROM Booking b
        WHERE b.flight.id = :flightId
        AND b.bookingStatus IN :statuses
        ORDER BY b.id
        """)
    List<Booking> findActiveBookingsForFlight(
            @Param("flightId") Long flightId,
            @Param("statuses") Collection<BookingStatus> statuses
    );


    @Query(
            value = """
        SELECT b.*
        FROM booking b
        JOIN flight f ON b.flight_id = f.id
        WHERE
            (CAST(:flightId AS BIGINT) IS NULL
                OR b.flight_id = :flightId)

            AND (
                CAST(:date AS DATE) IS NULL
                OR CAST(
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
            )

            AND (
                CAST(:bookingStatus AS VARCHAR) IS NULL
                OR b.booking_status = CAST(:bookingStatus AS VARCHAR)
            )
        """,
            countQuery = """
        SELECT COUNT(*)
        FROM booking b
        JOIN flight f ON b.flight_id = f.id
        WHERE
            (CAST(:flightId AS BIGINT) IS NULL
                OR b.flight_id = :flightId)

            AND (
                CAST(:date AS DATE) IS NULL
                OR CAST(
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
            )

            AND (
                CAST(:bookingStatus AS VARCHAR) IS NULL
                OR b.booking_status = CAST(:bookingStatus AS VARCHAR)
            )
        """,
            nativeQuery = true
    )
    Page<Booking> findBookingsWithFilters(
            @Param("flightId") Long flightId,
            @Param("date") LocalDate date,
            @Param("bookingStatus") String bookingStatus,
            Pageable pageable
    );


    @Query("""
    SELECT CASE WHEN COUNT(p) > 0 THEN true ELSE false END
    FROM Booking b
    JOIN b.passengers p
    WHERE b.flight.id = :flightId
    AND UPPER(p.passportNumber) = UPPER(:passportNumber)
    AND b.bookingStatus <> :excludedStatus
""")
    boolean existsPassengerOnFlight(
            @Param("flightId") Long flightId,
            @Param("passportNumber") String passportNumber,
            @Param("excludedStatus") BookingStatus excludedStatus
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT b FROM Booking b WHERE b.bookingReference = :reference")
    Optional<Booking> findByBookingReferenceForUpdate(
            @Param("reference") String reference
    );

    @Query("""
        SELECT v.booking.id
        FROM BookingVerification v
        WHERE v.booking.bookingStatus = :status
        AND v.expiresAt <= :currentTime
        """)
    List<Long> findExpiredPendingBookingIds(
            @Param("status") BookingStatus status,
            @Param("currentTime") Instant currentTime
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT b FROM Booking b WHERE b.id = :id")
    Optional<Booking> findByIdForUpdate(@Param("id") Long id);

    @Query("""
    SELECT CASE WHEN COUNT(p) > 0 THEN true ELSE false END
    FROM Booking b
    JOIN b.passengers p
    WHERE b.flight.id = :flightId
    AND b.id <> :bookingId
    AND UPPER(p.passportNumber) = UPPER(:passportNumber)
    AND b.bookingStatus <> :excludedStatus
""")
    boolean existsPassengerOnFlightInOtherBooking(
            @Param("flightId") Long flightId,
            @Param("passportNumber") String passportNumber,
            @Param("excludedStatus") BookingStatus excludedStatus,
            @Param("bookingId") Long bookingId
    );

}
