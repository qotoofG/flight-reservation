package com.flightreservation.service;

import com.flightreservation.config.PricingProperties;
import com.flightreservation.entity.Flight;
import com.flightreservation.enums.FlightClass;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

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

    // Demand-based pricing will plug in here later. For now it returns the plain base price.
    private BigDecimal calculateEffectiveBasePrice(Flight flight) {
        return flight.getBasePrice();
    }
}
