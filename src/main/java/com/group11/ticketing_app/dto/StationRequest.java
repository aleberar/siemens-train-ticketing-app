package com.group11.ticketing_app.dto;

import jakarta.validation.constraints.NotBlank;

public record StationRequest(
        @NotBlank String name,
        @NotBlank String code
) {
}
