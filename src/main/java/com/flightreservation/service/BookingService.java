package com.flightreservation.service;

import com.flightreservation.config.BookingProperties;
import com.flightreservation.dto.request.PassengerRequestDTO;
import com.flightreservation.dto.request.StartBookingRequestDTO;
import com.flightreservation.dto.request.VerifyBookingRequestDTO;
import com.flightreservation.dto.response.BookingResponseDTO;
import com.flightreservation.dto.response.StartBookingResponseDTO;
import com.flightreservation.entity.Booking;
import com.flightreservation.entity.BookingVerification;
import com.flightreservation.entity.Flight;
import com.flightreservation.entity.Passenger;
import com.flightreservation.enums.BookingStatus;
import com.flightreservation.enums.FlightStatus;
import com.flightreservation.exception.customexceptions.*;
import com.flightreservation.mapper.BookingMapper;
import com.flightreservation.repository.BookingRepository;
import com.flightreservation.repository.BookingVerificationRepository;
import com.flightreservation.repository.FlightRepository;
import com.flightreservation.util.BookingUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Slf4j
public class BookingService {
    private final BookingRepository bookingRepository;
    private final BookingMapper bookingMapper;
    private final FlightRepository flightRepository;
    private final BookingVerificationRepository bookingVerificationRepository;
    private final BookingUtils bookingUtils;
    private final PricingService pricingService;
    private final BookingProperties bookingProperties;

    private String generateUniqueBookingReference() {
        String reference;

        do {
            reference = bookingUtils.generateBookingReference();
        } while (bookingRepository.existsByBookingReference(reference));

        return reference;
    }

    private String normalize(String value) {
        return value.strip().toUpperCase(Locale.ROOT);
    }

    private void cancelBookingAndReleaseSeats(Booking booking){
        if (booking.getBookingStatus() != BookingStatus.PENDING_VERIFICATION) {
            return;
        }
        Flight flight = flightRepository.findByIdForUpdate(booking.getFlight().getId()).orElseThrow(
                () -> new FlightNotFoundException(booking.getFlight().getId())
        );
        flight.releaseSeats(booking.getPassengers().size());
        booking.cancel();
    }

    @Transactional(readOnly = true)
    public List<Long> findExpiredBookingIds() {
        return bookingRepository.findExpiredPendingBookingIds(
                BookingStatus.PENDING_VERIFICATION, Instant.now());
    }

    @Transactional
    public void expireBooking(Long bookingId){
        Booking booking = bookingRepository.findByIdForUpdate(bookingId).orElse(null);
        if (booking == null || booking.getBookingStatus() != BookingStatus.PENDING_VERIFICATION) {
            return;
        }
        BookingVerification verification = bookingVerificationRepository.findByBooking(booking).orElse(null);

        if (verification == null) {
            log.warn("Booking {} has no verification record; cancelling it and releasing its seats", bookingId);
        } else if (verification.getExpiresAt().isAfter(Instant.now())) {
            return;
        }
        cancelBookingAndReleaseSeats(booking);
    }

    @Transactional
    public StartBookingResponseDTO startBooking(StartBookingRequestDTO request){
        int passengerCount = request.getPassengers().size();
        String contactEmail = request.getContactEmail().strip().toLowerCase(Locale.ROOT);

        Set<String> passportNumbers = new HashSet<>();
        for (PassengerRequestDTO passenger : request.getPassengers()) {
            String passportNumber = normalize(passenger.getPassportNumber());
            if (!passportNumbers.add(passportNumber)) {
                throw new IllegalArgumentException(
                        "The same passenger cannot appear twice in one booking"
                );
            }
        }
        Flight flight = flightRepository.findByIdForUpdate(request.getFlightId()).orElseThrow(
                () -> new FlightNotFoundException(request.getFlightId())
        );
        if (flight.getFlightStatus() == FlightStatus.CANCELLED
            || flight.getFlightStatus() == FlightStatus.COMPLETED){
            throw new ConflictException("This flight is not available for booking");
        }
        if(!flight.getDepartureDateTime().toInstant()
                .isAfter(Instant.now().plus(bookingProperties.cutoffMinutes(), ChronoUnit.MINUTES))){
            throw new ConflictException("Bookings close "+ bookingProperties.cutoffMinutes()+ " minutes before departure.");
        }
        if(passengerCount > flight.getAvailableSeats()){
            throw new InsufficientSeatsException(passengerCount,flight.getAvailableSeats());
        }

        for (String passportNumber : passportNumbers) {
            if (bookingRepository.existsPassengerOnFlight(
                    flight.getId(), passportNumber, BookingStatus.CANCELLED)) {
                throw new ConflictException("This passenger is already booked on this flight");
            }
        }

        BigDecimal totalPrice = pricingService.calculateTotalPrice(flight, request.getFlightClass(), passengerCount);

        flight.holdSeats(passengerCount);

        String bookingReference = generateUniqueBookingReference();

        Booking booking = Booking.builder()
                .bookingReference(bookingReference)
                .contactEmail(contactEmail)
                .contactPhoneNumber(request.getContactPhoneNumber())
                .totalPrice(totalPrice)
                .flightClass(request.getFlightClass())
                .flight(flight)
                .build();

        request.getPassengers().forEach(passengerRequest -> {
            Passenger passenger = Passenger.builder()
                    .firstName(normalize(passengerRequest.getFirstName()))
                    .lastName(normalize(passengerRequest.getLastName()))
                    .dateOfBirth(passengerRequest.getDateOfBirth())
                    .passportNumber(normalize(passengerRequest.getPassportNumber()))
                    .build();
            booking.addPassenger(passenger);
        });
        Booking savedBooking = bookingRepository.save(booking);

        BookingVerification verification = BookingVerification.builder()
                .booking(savedBooking)
                .code(bookingUtils.generateVerificationCode())
                .expiresAt(bookingUtils.calculateVerificationExpiration(bookingProperties.verificationValidityMinutes()))
                .build();

        bookingVerificationRepository.save(verification);

        return bookingMapper.toStartBookingResponse(savedBooking, verification);
    }

    @Transactional(noRollbackFor = {
            ExpiredVerificationCodeException.class,
            InvalidVerificationCodeException.class,
            MaxVerificationAttemptsExceededException.class,
            FlightNoLongerAvailableException.class
    })
    public BookingResponseDTO verifyBooking(String bookingReference, VerifyBookingRequestDTO request){
        Booking booking = bookingRepository.findByBookingReferenceForUpdate(normalize(bookingReference)).orElseThrow(
                BookingNotFoundException::new
        );

        if (booking.getBookingStatus() != BookingStatus.PENDING_VERIFICATION){
            throw new ConflictException("This booking is no longer pending verification.");
        }

        BookingVerification bookingVerification = bookingVerificationRepository.findByBooking(booking).orElseThrow(
                () ->  new VerificationNotFoundException(normalize(bookingReference))
        );

        if(!bookingVerification.getExpiresAt().isAfter(Instant.now())){
            cancelBookingAndReleaseSeats(booking);
            throw new ExpiredVerificationCodeException();
        }
        String submittedCode = request.getCode().strip();
        boolean codeMatches = MessageDigest.isEqual(
                submittedCode.getBytes(StandardCharsets.UTF_8),
                bookingVerification.getCode().getBytes(StandardCharsets.UTF_8)
        );
        if(!codeMatches){
            bookingVerification.incrementFailedAttempts();

            if(bookingVerification.hasReachedMaxAttempts(bookingProperties.maxVerificationAttempts())){
                cancelBookingAndReleaseSeats(booking);
                throw new MaxVerificationAttemptsExceededException();
            }
            throw new InvalidVerificationCodeException();
        }
        Flight flight = flightRepository.findByIdForUpdate(booking.getFlight().getId()).orElseThrow(
                () -> new FlightNotFoundException(booking.getFlight().getId())
        );
        if (flight.getFlightStatus() == FlightStatus.CANCELLED
                || flight.getFlightStatus() == FlightStatus.COMPLETED
                || !flight.getDepartureDateTime().toInstant().isAfter(Instant.now())){
            cancelBookingAndReleaseSeats(booking);
            throw new FlightNoLongerAvailableException();
        }
        bookingVerification.markVerified();
        booking.confirm();

        return bookingMapper.toBookingResponse(booking);
    }

}
