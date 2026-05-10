package com.group11.ticketing_app.controller;

import com.group11.ticketing_app.dto.JourneyResponse;
import com.group11.ticketing_app.service.JourneySearchService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/routes")
public class RouteSearchController {

    private final JourneySearchService journeySearchService;

    public RouteSearchController(JourneySearchService journeySearchService) {
        this.journeySearchService = journeySearchService;
    }

    @GetMapping("/search")
    public List<JourneyResponse> searchRoutes(
            @RequestParam String from,
            @RequestParam String to
    ) {
        return journeySearchService.searchByStationName(from, to);
    }
}
