package com.flightreservation.enums;
import lombok.Getter;
import java.math.BigDecimal;


@Getter
public enum FlightClass {
    ECONOMY("1.0"),
    BUSINESS("1.8"),
    FIRST("2.5");

    private final BigDecimal multiplier;

    FlightClass(String multiplier) {
        this.multiplier = new BigDecimal(multiplier);
    }
}
