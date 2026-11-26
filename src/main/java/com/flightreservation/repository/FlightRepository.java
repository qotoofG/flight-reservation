package com.flightreservation.repository;

import com.flightreservation.entity.Flight;
import com.flightreservation.enums.FlightStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.ZonedDateTime;
import java.util.List;
import java.util.Optional;

public interface FlightRepository  extends JpaRepository<Flight,Long> {

    @Query("""
            SELECT f
            FROM Flight f
            WHERE f.departureAirportCode = :from
            AND f.arrivalAirportCode = :to
            AND f.departureDateTime >= :start
            AND f.departureDateTime < :end
            AND f.departureDateTime > :bookingCutoff
            AND f.availableSeats >= :seats
            AND f.flightStatus IN :status
            """)
    Page<Flight> searchAvailableFlights(
            @Param("from") String from,
            @Param("to") String to,
            @Param("start") ZonedDateTime start,
            @Param("end") ZonedDateTime end,
            @Param("bookingCutoff") ZonedDateTime bookingCutoff,
            @Param("status") List<FlightStatus> status,
            @Param("seats") int seats,
            Pageable pageable
    );

    boolean existsByFlightNumberAndDepartureDateTime(
            String flightNumber,
            ZonedDateTime departureDateTime
    );

    boolean existsByFlightNumberAndDepartureDateTimeAndIdNot(
            String flightNumber,
            ZonedDateTime departureDateTime,
            Long id
    );

    @Query("""
            SELECT f
            FROM Flight f
            WHERE f.arrivalDateTime < :currentTime
            AND f.flightStatus NOT IN :status
            """)
    List<Flight> findByArrivalDateTimeBeforeAndFlightStatusNotIn(
            @Param("currentTime") ZonedDateTime currentTime,
            @Param("status") List<FlightStatus> status
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT f FROM Flight f WHERE f.id = :flightId")
    Optional<Flight> findByIdForUpdate(@Param("flightId") Long flightId);
}
