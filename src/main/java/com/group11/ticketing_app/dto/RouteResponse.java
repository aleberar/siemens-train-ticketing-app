package com.group11.ticketing_app.dto;

import java.util.List;

public record RouteResponse(
        Long id,
        String name,
        List<RouteStopResponse> stops
) {
}
