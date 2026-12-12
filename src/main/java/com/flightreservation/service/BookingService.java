package com.flightreservation.service;

import com.flightreservation.config.BookingProperties;
import com.flightreservation.config.PricingProperties;
import com.flightreservation.dto.request.*;
import com.flightreservation.dto.response.BookingResponseDTO;
import com.flightreservation.dto.response.CancelBookingResponseDTO;
import com.flightreservation.dto.response.StartBookingResponseDTO;
import com.flightreservation.entity.Booking;
import com.flightreservation.entity.BookingVerification;
import com.flightreservation.entity.Flight;
import com.flightreservation.entity.Passenger;
import com.flightreservation.enums.BookingStatus;
import com.flightreservation.enums.FlightStatus;
import com.flightreservation.event.VerificationCodeRequestedEvent;
import com.flightreservation.exception.customexceptions.*;
import com.flightreservation.mapper.BookingMapper;
import com.flightreservation.repository.BookingRepository;
import com.flightreservation.repository.BookingVerificationRepository;
import com.flightreservation.repository.FlightRepository;
import com.flightreservation.util.BookingUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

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
    private final ApplicationEventPublisher eventPublisher;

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

    private Booking loadBookingForCustomer(String bookingReference, String lastName, boolean forUpdate) {
        String reference = normalize(bookingReference);

        Booking booking = (forUpdate
               ? bookingRepository.findByBookingReferenceForUpdate(reference)
               : bookingRepository.findByBookingReference(reference))
                .orElseThrow(InvalidBookingAccessException::new);

        boolean passengerFound = booking.getPassengers().stream()
                .anyMatch(passenger -> passenger.getLastName().equalsIgnoreCase(lastName.strip()));

        if (!passengerFound) {
            throw new InvalidBookingAccessException();
        }
        return booking;
    }

    private void cancelBookingAndReleaseSeats(Booking booking){

        if (booking.getBookingStatus() == BookingStatus.CANCELLED) {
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

        Booking booking = Booking.builder()
                .bookingReference(generateUniqueBookingReference())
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

        eventPublisher.publishEvent(
                new VerificationCodeRequestedEvent(
                        savedBooking.getContactEmail(),
                        savedBooking.getBookingReference(),
                        verification.getCode(),
                        bookingProperties.verificationValidityMinutes()
                )
        );

        return bookingMapper.toStartBookingResponse(savedBooking,verification);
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

        return bookingMapper.toCustomerBookingResponse(booking);
    }

    @Transactional
    public CancelBookingResponseDTO cancelBooking(String bookingReference, String lastName){

        Booking booking = loadBookingForCustomer(bookingReference, lastName, true);

        if (booking.getBookingStatus() == BookingStatus.CANCELLED) {
            throw new ConflictException("Booking is already cancelled.");
        }

        Flight flight = booking.getFlight();
        if(flight.getFlightStatus() == FlightStatus.COMPLETED
           || !flight.getDepartureDateTime().toInstant().isAfter(Instant.now())){
            throw new ConflictException("This flight has already departed, so the booking can no longer be cancelled.");
        }

        boolean wasConfirmed = booking.getBookingStatus() == BookingStatus.CONFIRMED;
        boolean withinRefundWindow = !booking.getCreatedAt()
                .isBefore(Instant.now().minus(bookingProperties.refundWindowHours(), ChronoUnit.HOURS));
        boolean refundEligible = wasConfirmed && withinRefundWindow;

        cancelBookingAndReleaseSeats(booking);

        String message;
        if (!wasConfirmed) {
            message = "Booking cancelled.";
        } else if (refundEligible) {
            message = "Booking cancelled. Eligible for a refund.";
        } else {
            message = "Booking cancelled. Not eligible for a refund.";
        }

        return new CancelBookingResponseDTO(
                refundEligible,
                booking.getBookingReference(),
                booking.getBookingStatus(),
                message
        );
    }

    @Transactional(readOnly = true)
    public BookingResponseDTO getBooking(String bookingReference, String lastName){

        Booking booking = loadBookingForCustomer(bookingReference, lastName, false);

        return bookingMapper.toCustomerBookingResponse(booking);
    }

    @Transactional
    public BookingResponseDTO updateBooking(String bookingReference, String lastName, UpdateBookingRequestDTO request){

        Booking booking = loadBookingForCustomer(bookingReference, lastName, true);


        if(booking.getBookingStatus() != BookingStatus.CONFIRMED){
            throw new ConflictException("Updates are only allowed for confirmed bookings.");
        }

        if (!booking.getFlight().getDepartureDateTime().toInstant().isAfter(Instant.now())) {
            throw new ConflictException("This flight has already departed, so the booking can no longer be updated.");
        }

        if (request.getPassengers() == null
                && request.getContactEmail() == null
                && request.getContactPhoneNumber() == null) {
            throw new IllegalArgumentException("At least one field must be provided for update.");
        }

        Map<Long, Passenger> passengersById = booking.getPassengers().stream()
                .collect(Collectors.toMap(Passenger::getId, Function.identity()));
        Map<Long, String> newPassports = new HashMap<>();

        if(request.getPassengers() != null){
            Set<Long> seenIds = new HashSet<>();

            for (PassengerUpdateDTO update : request.getPassengers()){

                if(!seenIds.add(update.getPassengerId())){
                    throw new IllegalArgumentException("Duplicate passenger ID in update request.");
                }
                if (!passengersById.containsKey(update.getPassengerId())) {
                    throw new IllegalArgumentException("Passenger does not belong to this booking.");
                }
                if (update.getFirstName() == null
                        && update.getLastName() == null
                        && update.getDateOfBirth() == null
                        && update.getPassportNumber() == null) {
                    throw new IllegalArgumentException("At least one passenger field must be provided.");
                }

                if (update.getPassportNumber() != null) {
                    newPassports.put(update.getPassengerId(), normalize(update.getPassportNumber()));
                }
            }
        }
        if (!newPassports.isEmpty()) {
            Set<String> finalPassports = new HashSet<>();
            for (Passenger passenger : booking.getPassengers()) {
                String passport = newPassports.getOrDefault(
                        passenger.getId(), normalize(passenger.getPassportNumber()));
                if (!finalPassports.add(passport)) {
                    throw new IllegalArgumentException("The same passport number cannot appear twice in one booking.");
                }
            }

            Flight flight = flightRepository.findByIdForUpdate(booking.getFlight().getId()).orElseThrow(
                    () -> new FlightNotFoundException(booking.getFlight().getId())
            );

            for (Map.Entry<Long, String> entry : newPassports.entrySet()) {
                Passenger passenger = passengersById.get(entry.getKey());
                boolean changed = !entry.getValue().equals(normalize(passenger.getPassportNumber()));

                if (changed && bookingRepository.existsPassengerOnFlightInOtherBooking(
                        flight.getId(), entry.getValue(), BookingStatus.CANCELLED, booking.getId())) {
                    throw new ConflictException("This passenger is already booked on this flight.");
                }
            }
        }
        if (request.getPassengers() != null){
            for (PassengerUpdateDTO passengerUpdate : request.getPassengers()){
                Passenger passenger = passengersById.get(passengerUpdate.getPassengerId());

                if (passengerUpdate.getFirstName() != null) {
                    passenger.setFirstName(passengerUpdate.getFirstName().strip());
                }

                if (passengerUpdate.getLastName() != null) {
                    passenger.setLastName(passengerUpdate.getLastName().strip());
                }

                if (passengerUpdate.getDateOfBirth() != null) {
                    passenger.setDateOfBirth(passengerUpdate.getDateOfBirth());
                }
                if (passengerUpdate.getPassportNumber() != null){
                    passenger.setPassportNumber(newPassports.get(passengerUpdate.getPassengerId()));
                }
            }
        }

        if(request.getContactEmail() != null){
            booking.setContactEmail(request.getContactEmail().strip().toLowerCase(Locale.ROOT));
        }

        if(request.getContactPhoneNumber() != null){
            booking.setContactPhoneNumber(request.getContactPhoneNumber().strip());
        }

        return bookingMapper.toCustomerBookingResponse(booking);
    }

}
