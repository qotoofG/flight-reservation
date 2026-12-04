package com.flightreservation.config;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@ConfigurationProperties(prefix = "booking")
@Validated
public record BookingProperties(
        @NotNull
        @Min(1)
        Integer cutoffMinutes,

        @NotNull
        @Min(1)
        Integer verificationValidityMinutes,

        @NotNull
        @Min(1)
        Integer maxVerificationAttempts,

        @NotNull
        @Min(1)
        Integer refundWindowHours
) {
}
