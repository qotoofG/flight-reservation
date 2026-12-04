package com.flightreservation.entity;

import com.flightreservation.enums.BookingStatus;
import com.flightreservation.enums.FlightClass;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.hibernate.annotations.BatchSize;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "booking")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@ToString(exclude = {"flight","passengers"})
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(min = 6, max = 6)
    @Column(unique = true,nullable = false,updatable = false,length = 6)
    private String bookingReference;

    @Setter
    @Email
    @NotBlank
    @Column(nullable = false)
    private String contactEmail;

    @Setter
    @NotBlank
    @Size(max = 20)
    @Column(nullable = false, length = 20)
    private String contactPhoneNumber;

    @Setter
    @Positive
    @NotNull
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal totalPrice;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    private Instant cancelledAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "flight_class",nullable = false)
    private FlightClass flightClass;

    @Enumerated(EnumType.STRING)
    @Column(name = "booking_status",nullable = false)
    private BookingStatus bookingStatus;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "flight_id", nullable = false)
    private Flight flight;

    @BatchSize(size = 20)
    @ManyToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinTable(name = "booking_passenger",
            joinColumns = @JoinColumn(name = "booking_id"),
            inverseJoinColumns = @JoinColumn(name = "passenger_id"))
    private Set<Passenger> passengers = new HashSet<>();

    @Builder
    private Booking(String bookingReference,String contactEmail,String contactPhoneNumber,BigDecimal totalPrice,FlightClass flightClass,Flight flight){
        this.bookingReference = bookingReference;
        this.contactEmail = contactEmail;
        this.contactPhoneNumber = contactPhoneNumber;
        this.totalPrice = totalPrice;
        this.bookingStatus = BookingStatus.PENDING_VERIFICATION;
        this.flightClass = flightClass;
        this.flight = flight;

    }

    public void cancel(){
        this.cancelledAt = Instant.now();
        this.bookingStatus = BookingStatus.CANCELLED;
    }

    public void confirm(){
        this.bookingStatus = BookingStatus.CONFIRMED;
    }

    public void complete(){
        this.bookingStatus = BookingStatus.COMPLETED;
    }

    public void addPassenger(Passenger passenger) {
        this.passengers.add(passenger);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Booking other)) return false;
        return id != null && id.equals(other.getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

}
