package com.group11.ticketing_app.controller;

import com.group11.ticketing_app.dto.RecommendationPriority;
import com.group11.ticketing_app.dto.RouteRecommendationResponse;
import com.group11.ticketing_app.service.RouteRecommendationService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/routes")
public class RouteRecommendationController {

    private final RouteRecommendationService routeRecommendationService;

    public RouteRecommendationController(RouteRecommendationService routeRecommendationService) {
        this.routeRecommendationService = routeRecommendationService;
    }

    @GetMapping("/recommend")
    public RouteRecommendationResponse recommendRoute(
            @RequestParam String from,
            @RequestParam String to,
            @RequestParam RecommendationPriority priority
    ) {
        return routeRecommendationService.recommend(from, to, priority);
    }
}
