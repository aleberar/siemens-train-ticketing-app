package com.group11.ticketing_app.dto;

import java.time.LocalDateTime;

public record BookingResponse(
        Long bookingId,
        Long trainId,
        String trainNumber,
        String customerName,
        String customerEmail,
        int numberOfTickets,
        int remainingSeats,
        LocalDateTime bookedAt
) {
}
