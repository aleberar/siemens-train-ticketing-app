package com.group11.ticketing_app.dto;

public record RouteRecommendationResponse(
        RecommendationPriority selectedPriority,
        JourneyResponse recommendedJourney,
        String explanation,
        int comparedAlternativesCount
) {
}
