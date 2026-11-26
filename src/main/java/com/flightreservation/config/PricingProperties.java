package com.flightreservation.config;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;

@Validated
@ConfigurationProperties(prefix = "booking.pricing")
public record PricingProperties(
        @NotNull @DecimalMin(value = "0.0", inclusive = false) BigDecimal feeRate,
        @NotNull @DecimalMin(value = "0.0", inclusive = false) BigDecimal taxRate
) {}
