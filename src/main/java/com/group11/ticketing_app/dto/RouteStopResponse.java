package com.group11.ticketing_app.dto;

public record RouteStopResponse(
        Long stationId,
        String stationName,
        String stationCode,
        int stopOrder,
        int arrivalMinutesFromStart,
        int departureMinutesFromStart
) {
}
