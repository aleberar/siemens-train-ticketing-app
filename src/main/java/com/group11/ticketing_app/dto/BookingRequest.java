package com.group11.ticketing_app.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record BookingRequest(
        @NotNull Long trainId,
        @NotBlank String customerName,
        @Email @NotBlank String customerEmail,
        @Min(value = 1, message = "numberOfTickets must be greater than 0") int numberOfTickets
) {
}
