package com.flightreservation.entity;

import com.flightreservation.enums.FlightStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.hibernate.annotations.BatchSize;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.ZonedDateTime;

@BatchSize(size = 20)
@Entity
@Table(name = "flight",
        uniqueConstraints = @UniqueConstraint(columnNames = {"flightNumber", "departureDateTime"}),
        indexes = @Index(name = "idx_flight_route_date",
                columnList = "departureAirportCode, arrivalAirportCode, departureDateTime"))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@ToString
public class Flight {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    @NotBlank
    @Column(nullable = false, updatable = false)
    private String flightNumber;

    @Setter
    @NotBlank
    @Column(nullable = false)
    private String airline;

    @Setter
    @NotBlank
    @Size(min = 3, max = 3)
    @Column(nullable = false, length = 3)
    private String departureAirportCode;

    @Setter
    @NotBlank
    @Size(min = 3, max = 3)
    @Column(nullable = false, length = 3)
    private String arrivalAirportCode;

    @Setter
    @NotNull
    @Column(nullable = false)
    private ZonedDateTime departureDateTime;

    @Setter
    @NotNull
    @Column(nullable = false)
    private ZonedDateTime arrivalDateTime;

    @Setter
    @Positive
    @NotNull
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal basePrice;


    @Positive
    @Column(nullable = false, updatable = false)
    private int capacity;

    @Setter
    @Enumerated(EnumType.STRING)
    @Column(name = "flight_status",nullable = false)
    private FlightStatus flightStatus;

    @Column(nullable = false)
    @Min(0)
    private int availableSeats;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Builder
    private Flight (String flightNumber, String airline,String departureAirportCode,String arrivalAirportCode,ZonedDateTime departureDateTime,ZonedDateTime arrivalDateTime,BigDecimal basePrice,int capacity){
        this.flightNumber = flightNumber;
        this.airline = airline;
        this.departureAirportCode = departureAirportCode;
        this.arrivalAirportCode = arrivalAirportCode;
        this.departureDateTime = departureDateTime;
        this.arrivalDateTime = arrivalDateTime;
        this.basePrice = basePrice;
        this.capacity = capacity;
        this.availableSeats = capacity;
        this.flightStatus = FlightStatus.SCHEDULED;
    }

    public void holdSeats(int numberOfSeats){
        if (numberOfSeats <= 0) {
            throw new IllegalArgumentException("Number of seats must be positive");
        }
        if (numberOfSeats > this.availableSeats) {
            throw new IllegalStateException("Not enough available seats");
        }
        this.availableSeats -= numberOfSeats;
    }

    public void releaseSeats(int numberOfSeats) {
        if (numberOfSeats <= 0) {
            throw new IllegalArgumentException("Number of seats must be positive");
        }
        if (this.availableSeats + numberOfSeats > this.capacity) {
            throw new IllegalStateException("Cannot release more seats than the flight capacity");
        }
        this.availableSeats += numberOfSeats;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Flight other)) return false;
        return id != null && id.equals(other.getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

}
