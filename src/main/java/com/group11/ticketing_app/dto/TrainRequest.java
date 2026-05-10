package com.group11.ticketing_app.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalTime;

public record TrainRequest(
        @NotBlank String trainNumber,
        @NotNull Long routeId,
        @NotNull LocalTime departureTime,
        @Min(1) int capacity
) {
}
