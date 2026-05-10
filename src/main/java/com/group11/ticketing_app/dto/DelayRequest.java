package com.group11.ticketing_app.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record DelayRequest(
        @Min(value = 0, message = "delayMinutes must be zero or greater") int delayMinutes,
        @NotBlank String reason
) {
}
