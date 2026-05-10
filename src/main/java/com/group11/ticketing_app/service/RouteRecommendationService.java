package com.group11.ticketing_app.service;

import com.group11.ticketing_app.dto.JourneyResponse;
import com.group11.ticketing_app.dto.RecommendationPriority;
import com.group11.ticketing_app.dto.RouteRecommendationResponse;
import com.group11.ticketing_app.entity.Train;
import com.group11.ticketing_app.entity.TrainStatus;
import com.group11.ticketing_app.repository.TrainRepository;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class RouteRecommendationService {

    private final JourneySearchService journeySearchService;
    private final TrainRepository trainRepository;

    public RouteRecommendationService(JourneySearchService journeySearchService, TrainRepository trainRepository) {
        this.journeySearchService = journeySearchService;
        this.trainRepository = trainRepository;
    }

    public RouteRecommendationResponse recommend(String fromStationName, String toStationName, RecommendationPriority priority) {
        List<JourneyResponse> alternatives = journeySearchService.searchByStationName(fromStationName, toStationName);
        JourneyResponse recommended = alternatives.stream()
                .min(comparatorFor(priority))
                .orElseThrow();

        return new RouteRecommendationResponse(
                priority,
                recommended,
                explanationFor(priority, recommended),
                alternatives.size()
        );
    }

    private Comparator<JourneyResponse> comparatorFor(RecommendationPriority priority) {
        return switch (priority) {
            case FASTEST -> Comparator
                    .comparingLong(this::durationMinutes)
                    .thenComparingInt(JourneyResponse::changeovers)
                    .thenComparing(JourneyResponse::arrivalTime);
            case FEWEST_CHANGES -> Comparator
                    .comparingInt(JourneyResponse::changeovers)
                    .thenComparingLong(this::durationMinutes)
                    .thenComparing(JourneyResponse::arrivalTime);
            case EARLIEST_ARRIVAL -> Comparator
                    .comparing(JourneyResponse::arrivalTime)
                    .thenComparingLong(this::durationMinutes)
                    .thenComparingInt(JourneyResponse::changeovers);
            case MOST_RELIABLE -> Comparator
                    .comparingInt(this::delayedTrainCount)
                    .thenComparingInt(this::totalDelayMinutes)
                    .thenComparingInt(JourneyResponse::changeovers)
                    .thenComparingLong(this::durationMinutes);
        };
    }

    private String explanationFor(RecommendationPriority priority, JourneyResponse journey) {
        return switch (priority) {
            case FASTEST -> "Selected because it has the shortest total travel duration: " + journey.totalDuration() + ".";
            case FEWEST_CHANGES -> "Selected because it has the fewest train changes: " + journey.changeovers() + ".";
            case EARLIEST_ARRIVAL -> "Selected because it arrives earliest at " + journey.arrivalTime() + ".";
            case MOST_RELIABLE -> "Selected because it has " + delayedTrainCount(journey)
                    + " delayed train(s) and " + totalDelayMinutes(journey) + " total delay minute(s).";
        };
    }

    private long durationMinutes(JourneyResponse journey) {
        Duration duration = Duration.between(journey.departureTime(), journey.arrivalTime());
        if (duration.isNegative()) {
            duration = duration.plusDays(1);
        }
        return duration.toMinutes();
    }

    private int delayedTrainCount(JourneyResponse journey) {
        Map<Long, Train> trains = trainsById(journey);
        return (int) journey.legs().stream()
                .map(leg -> trains.get(leg.trainId()))
                .filter(train -> train != null && train.getStatus() == TrainStatus.DELAYED)
                .count();
    }

    private int totalDelayMinutes(JourneyResponse journey) {
        Map<Long, Train> trains = trainsById(journey);
        return journey.legs().stream()
                .map(leg -> trains.get(leg.trainId()))
                .filter(train -> train != null)
                .mapToInt(Train::getDelayMinutes)
                .sum();
    }

    private Map<Long, Train> trainsById(JourneyResponse journey) {
        List<Long> trainIds = journey.legs().stream()
                .map(leg -> leg.trainId())
                .distinct()
                .toList();
        return trainRepository.findAllById(trainIds).stream()
                .collect(Collectors.toMap(Train::getId, Function.identity()));
    }
}
