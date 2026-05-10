package com.group11.ticketing_app.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record RouteRequest(
        @NotBlank String name,
        @Valid @NotNull @Size(min = 2, message = "A route must contain at least two stations") List<RouteStopRequest> stops
) {
}
