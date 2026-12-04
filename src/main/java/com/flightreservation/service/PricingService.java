package com.flightreservation.service;

import com.flightreservation.config.PricingProperties;
import com.flightreservation.entity.Flight;
import com.flightreservation.enums.FlightClass;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.ZonedDateTime;

@Component
@RequiredArgsConstructor
public class PricingService {

    private final PricingProperties properties;

    public BigDecimal calculateTotalPrice(Flight flight, FlightClass flightClass, int passengerCount) {
        BigDecimal basePrice = calculateEffectiveBasePrice(flight);
        BigDecimal pricePerPassenger = basePrice.multiply(flightClass.getMultiplier());
        BigDecimal subtotal = pricePerPassenger.multiply(BigDecimal.valueOf(passengerCount));
        BigDecimal fees = subtotal.multiply(properties.feeRate());
        BigDecimal taxes = subtotal.multiply(properties.taxRate());
        return subtotal.add(fees).add(taxes).setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal calculateRemainingSeatPercentage(Flight flight){
        return BigDecimal.valueOf(flight.getAvailableSeats())
                .multiply(BigDecimal.valueOf(100))
                .divide(BigDecimal.valueOf(flight.getCapacity()), 6, RoundingMode.HALF_UP);
    }

    private BigDecimal calculateSeatPriceIncrease(Flight flight){
        BigDecimal remainingPercentage = calculateRemainingSeatPercentage(flight);
        if (remainingPercentage.compareTo(
                BigDecimal.valueOf(properties.seatTier1Threshold())) > 0) {
            return BigDecimal.ZERO;
        }
        if (remainingPercentage.compareTo(
                BigDecimal.valueOf(properties.seatTier2Threshold())) > 0) {
            return properties.seatTier1Increase();
        }
        if (remainingPercentage.compareTo(
                BigDecimal.valueOf(properties.seatTier3Threshold())) > 0) {
            return properties.seatTier2Increase();
        }
        return properties.seatTier3Increase();
    }

    private BigDecimal calculateDeparturePriceIncrease(Flight flight){
        Duration timeUntilDeparture = Duration.between(
                ZonedDateTime.now(),
                flight.getDepartureDateTime()
        );
        if (timeUntilDeparture.isNegative()) {
            return BigDecimal.ZERO;
        }
        Duration threshold = Duration.ofDays(properties.departureThresholdDays());
        if (timeUntilDeparture.compareTo(threshold) <= 0) {
            return properties.departureIncrease();
        }
        return BigDecimal.ZERO;
    }

    // Demand-based pricing
    public BigDecimal calculateEffectiveBasePrice(Flight flight) {
        BigDecimal seatIncrease = calculateSeatPriceIncrease(flight);
        BigDecimal departureIncrease = calculateDeparturePriceIncrease(flight);
        BigDecimal totalIncrease = BigDecimal.ONE
                .add(seatIncrease)
                .add(departureIncrease);
        return flight.getBasePrice()
                .multiply(totalIncrease)
                .setScale(2, RoundingMode.HALF_UP);
    }
}
