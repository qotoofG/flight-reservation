package com.flightreservation.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

@Entity
@Table(name = "bookingVerification")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@ToString(exclude = {"code","booking"})
public class BookingVerification {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 6)
    private String code;

    @Column(nullable = false)
    private int failedAttempts = 0;

    @CreationTimestamp
    @Column(nullable = false,updatable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant expiresAt;

    private Instant verifiedAt;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "booking_id", nullable = false, unique = true)
    private Booking booking;

    public void renewCode(String newCode, Instant newExpiry){
        this.code = newCode;
        this.expiresAt = newExpiry;
    }

    public void markVerified(){
        this.verifiedAt = Instant.now();
    }

    public void incrementFailedAttempts() {
        this.failedAttempts++;
    }

    public boolean hasReachedMaxAttempts(int maxAttempts) {
        return failedAttempts >= maxAttempts;
    }

    @Builder
    private BookingVerification(Booking booking, String code, Instant expiresAt) {
        this.booking = booking;
        this.code = code;
        this.expiresAt = expiresAt;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof BookingVerification other)) return false;
        return id != null && id.equals(other.getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

}
