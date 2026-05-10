package com.group11.ticketing_app.dto;

import java.time.LocalTime;
import java.util.List;

public record JourneyResponse(
        String departureStation,
        String arrivalStation,
        LocalTime departureTime,
        LocalTime arrivalTime,
        String totalDuration,
        int changeovers,
        List<String> changeoverStations,
        List<JourneyLegResponse> legs
) {
}
