package com.flightreservation.config;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;

@Validated
@ConfigurationProperties(prefix = "booking.pricing")
public record PricingProperties(
        @NotNull @DecimalMin(value = "0.0", inclusive = false)
        BigDecimal feeRate,

        @NotNull @DecimalMin(value = "0.0", inclusive = false)
        BigDecimal taxRate,

        @NotNull @Min(1) @Max(100)
        Integer seatTier1Threshold,

        @NotNull @Min(1) @Max(100)
        Integer seatTier2Threshold,

        @NotNull @Min(1) @Max(100)
        Integer seatTier3Threshold,

        @NotNull @DecimalMin("0.0")
        BigDecimal seatTier1Increase,

        @NotNull @DecimalMin("0.0")
        BigDecimal seatTier2Increase,

        @NotNull @DecimalMin("0.0")
        BigDecimal seatTier3Increase,

        @Min(1)
        int departureThresholdDays,

        @NotNull @DecimalMin("0.0")
        BigDecimal departureIncrease
) {
        public PricingProperties {
                if (seatTier1Threshold != null && seatTier2Threshold != null && seatTier3Threshold != null
                        && (seatTier1Threshold <= seatTier2Threshold || seatTier2Threshold <= seatTier3Threshold)) {
                        throw new IllegalArgumentException(
                                "Seat thresholds must be in descending order: tier1 > tier2 > tier3");
                }
        }

}
