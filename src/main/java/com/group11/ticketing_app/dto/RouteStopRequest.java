package com.group11.ticketing_app.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record RouteStopRequest(
        @NotNull Long stationId,
        @Min(1) int stopOrder,
        @Min(0) int arrivalMinutesFromStart,
        @Min(0) int departureMinutesFromStart
) {
}
