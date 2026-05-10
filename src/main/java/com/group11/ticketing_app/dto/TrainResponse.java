package com.group11.ticketing_app.dto;

import com.group11.ticketing_app.entity.TrainStatus;

import java.time.LocalTime;

public record TrainResponse(
        Long id,
        String trainNumber,
        Long routeId,
        String routeName,
        LocalTime departureTime,
        int capacity,
        int availableSeats,
        TrainStatus status,
        int delayMinutes,
        String delayReason
) {
}
