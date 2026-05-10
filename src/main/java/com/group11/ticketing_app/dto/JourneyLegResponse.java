package com.group11.ticketing_app.dto;

import java.time.LocalTime;

public record JourneyLegResponse(
        Long trainId,
        String trainNumber,
        String departureStation,
        String arrivalStation,
        LocalTime departureTime,
        LocalTime arrivalTime
) {
}
